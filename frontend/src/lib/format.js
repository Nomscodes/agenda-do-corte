const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
export const money = (v) => brl.format(Number(v) || 0).replace(/\u00a0/g, ' ')

/** "45,50" ou "45.5" -> 45.5 (NaN se invalido) */
export const parseMoney = (txt) => {
  const n = parseFloat(String(txt).replace(/\./g, '').replace(',', '.'))
  return Number.isFinite(n) ? n : NaN
}

export const digits = (txt) => String(txt || '').replace(/\D/g, '')

/** CPF 000.000.000-00 ou CNPJ 00.000.000/0000-00, conforme o número de dígitos. */
export const maskDocumento = (txt) => {
  const d = digits(txt).slice(0, 14)
  if (d.length <= 11) {
    let s = d.slice(0, 3)
    if (d.length > 3) s += '.' + d.slice(3, 6)
    if (d.length > 6) s += '.' + d.slice(6, 9)
    if (d.length > 9) s += '-' + d.slice(9, 11)
    return s
  }
  let s = d.slice(0, 2) + '.' + d.slice(2, 5) + '.' + d.slice(5, 8) + '/' + d.slice(8, 12)
  if (d.length > 12) s += '-' + d.slice(12, 14)
  return s
}

/** Valor em reais com centavos fixos: digitar 4500 mostra 45,00. Máximo de 8 dígitos inteiros e 2 decimais. */
export const maskMoney = (txt) => {
  const d = digits(txt).replace(/^0+(?=\d)/, '').slice(0, 10)
  if (!d) return ''
  const p = d.padStart(3, '0')
  return `${p.slice(0, -2)},${p.slice(-2)}`
}

/** Mascara de telefone brasileiro: (62) 99999-0000 */
export const maskPhone = (txt) => {
  const d = digits(txt).slice(0, 11)
  if (d.length <= 2) return d
  if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`
  if (d.length <= 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`
  return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`
}

export const initials = (name = '') =>
  name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0]).join('').toUpperCase()

export const slugify = (txt) =>
  String(txt).normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
    .replace(/[^a-z0-9]+/g, '-').replace(/^-+|-+$/g, '')

export const isEmail = (v) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)

export const plural = (n, one, many) => (n === 1 ? one : many)
