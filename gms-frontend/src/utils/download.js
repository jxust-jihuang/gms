/**
 * 把后端返回的二进制响应保存为文件
 * @param {object} response axios 响应对象（responseType: 'blob'）
 * @param {string} fallbackName 无法从响应头解析文件名时使用的名称
 */
export function downloadBlob(response, fallbackName) {
  const blob = response.data instanceof Blob
    ? response.data
    : new Blob([response.data], { type: 'application/octet-stream' })
  let filename = fallbackName
  const disposition = response.headers && (response.headers['content-disposition'] || response.headers['Content-Disposition'])
  if (disposition) {
    const utf8 = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
    const plain = /filename="?([^";]+)"?/i.exec(disposition)
    if (utf8) {
      try { filename = decodeURIComponent(utf8[1]) } catch (e) { /* 保底使用默认名 */ }
    } else if (plain && plain[1]) {
      try { filename = decodeURIComponent(plain[1]) } catch (e) { filename = plain[1] }
    }
  }
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
