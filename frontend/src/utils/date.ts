export function pad2(value: number): string {
  return String(value).padStart(2, '0')
}

export function nowDateTime(): string {
  const date = new Date()
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())} ${pad2(
    date.getHours(),
  )}:${pad2(date.getMinutes())}`
}

export function formatMoney(value: number | string | null | undefined): string {
  const number = Number(value ?? 0)
  return (Number.isFinite(number) ? number : 0).toFixed(2)
}