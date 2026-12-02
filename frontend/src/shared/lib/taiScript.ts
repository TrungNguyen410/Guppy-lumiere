const dangTai = new Map<string, Promise<void>>()

/** Nạp script bên ngoài một lần duy nhất; các lần gọi sau dùng lại cùng Promise. */
export function taiScript(src: string): Promise<void> {
  const daCo = dangTai.get(src)
  if (daCo) return daCo
  const hua = new Promise<void>((xong, loi) => {
    const the = document.createElement('script')
    the.src = src
    the.async = true
    the.defer = true
    the.onload = () => xong()
    the.onerror = () => {
      dangTai.delete(src)
      the.remove()
      loi(new Error(`Không tải được ${src}`))
    }
    document.head.appendChild(the)
  })
  dangTai.set(src, hua)
  return hua
}
