import type { Auth } from '@firebase/auth'
import type { CauHinhFirebase, NhaCungCapMangXaHoi } from '@/entities/nguoi-dung/model'

const TEN_APP = 'guppy-lumiere'

/** Kết quả gửi cho backend. */
export interface KetQuaFirebase {
  idToken: string
  /** Access token của Google/Facebook: backend dùng để hỏi email khi ID token không có. */
  maTruyCap: string | null
}

/** Firebase đã tải xong: bấm nút là gọi signInWithPopup, không phải chờ tải thư viện. */
export interface FirebaseSanSang {
  /** Mở cửa sổ đăng nhập, trả về ID token Firebase kèm access token của nhà cung cấp. */
  dangNhap(nhaCungCap: NhaCungCapMangXaHoi): Promise<KetQuaFirebase>
}

let dangTai: { khoa: string; sanSang: Promise<FirebaseSanSang> } | null = null

/**
 * Tải Firebase Auth (tách chunk riêng, chỉ tải khi trang có nút đăng nhập) và khởi tạo một lần.
 * Phiên Firebase chỉ giữ trong bộ nhớ: lấy xong ID token là đăng xuất Firebase,
 * phiên đăng nhập của cửa hàng là JWT do backend cấp.
 */
export function taiFirebase(cauHinh: CauHinhFirebase): Promise<FirebaseSanSang> {
  const khoa = `${cauHinh.projectId}|${cauHinh.apiKey}|${cauHinh.authDomain}`
  if (dangTai?.khoa !== khoa) {
    const sanSang = khoiTao(cauHinh)
    dangTai = { khoa, sanSang }
    // Tải lỗi (mất mạng) thì lần sau thử lại từ đầu
    sanSang.catch(() => {
      if (dangTai?.sanSang === sanSang) dangTai = null
    })
  }
  return dangTai.sanSang
}

async function khoiTao(cauHinh: CauHinhFirebase): Promise<FirebaseSanSang> {
  const [{ initializeApp, getApps, deleteApp }, fa] = await Promise.all([import('@firebase/app'), import('@firebase/auth')])
  const cu = getApps().find((app) => app.name === TEN_APP)
  if (cu) await deleteApp(cu)
  const app = initializeApp(cauHinh, TEN_APP)
  const auth: Auth = fa.initializeAuth(app, {
    persistence: fa.inMemoryPersistence,
    popupRedirectResolver: fa.browserPopupRedirectResolver,
  })
  auth.languageCode = 'vi'

  return {
    // signInWithPopup phải được gọi ngay trong lúc bấm, nếu chờ việc khác trước thì trình duyệt chặn cửa sổ.
    // Trên máy tính, lần bấm đầu Firebase còn tải iframe của authDomain nên mạng chậm vẫn có thể bị chặn:
    // thongBaoLoiFirebase khi đó bảo khách bấm lại
    async dangNhap(nhaCungCap) {
      const laGoogle = nhaCungCap === 'GOOGLE'
      const nhaCungCapFirebase = laGoogle ? new fa.GoogleAuthProvider() : new fa.FacebookAuthProvider()
      if (laGoogle) {
        nhaCungCapFirebase.setCustomParameters({ prompt: 'select_account' })
      } else {
        nhaCungCapFirebase.addScope('email')
        // Khách từng bỏ quyền email thì Facebook hỏi lại thay vì im lặng không trả email
        nhaCungCapFirebase.setCustomParameters({ auth_type: 'rerequest' })
      }
      const ketQua = await fa.signInWithPopup(auth, nhaCungCapFirebase)
      try {
        const chungThuc = laGoogle
          ? fa.GoogleAuthProvider.credentialFromResult(ketQua)
          : fa.FacebookAuthProvider.credentialFromResult(ketQua)
        return { idToken: await ketQua.user.getIdToken(), maTruyCap: chungThuc?.accessToken ?? null }
      } finally {
        await fa.signOut(auth)
      }
    },
  }
}

/** Câu báo lỗi cho khách; null khi khách tự đóng cửa sổ (không cần báo gì). */
export function thongBaoLoiFirebase(loi: unknown): string | null {
  const ma = typeof loi === 'object' && loi !== null && 'code' in loi ? String(loi.code) : ''
  switch (ma) {
    case 'auth/popup-closed-by-user':
    case 'auth/cancelled-popup-request':
    case 'auth/user-cancelled':
      return null
    case 'auth/popup-blocked':
      return 'Cửa sổ đăng nhập chưa mở được. Bấm lại nút một lần nữa; nếu vẫn không được, cho phép cửa sổ bật lên ở trang này.'
    case 'auth/account-exists-with-different-credential':
      return 'Email này đã đăng nhập bằng cách khác trước đó. Hãy dùng lại cách đăng nhập cũ.'
    case 'auth/web-storage-unsupported':
      return 'Trình duyệt đang chặn cookie bên thứ ba nên không đăng nhập được. Cho phép cookie cho trang này hoặc đăng nhập bằng email.'
    case 'auth/network-request-failed':
      return 'Không kết nối được, kiểm tra mạng rồi thử lại.'
    case 'auth/unauthorized-domain':
      return 'Tên miền này chưa có trong Authorized domains của Firebase.'
    case 'auth/operation-not-allowed':
      return 'Cách đăng nhập này chưa được bật trong Firebase Authentication.'
    case 'auth/invalid-api-key':
    case 'auth/api-key-not-valid.-please-pass-a-valid-api-key.':
      return 'API key Firebase của cửa hàng không đúng.'
    default:
      return 'Không đăng nhập được, vui lòng thử lại.'
  }
}
