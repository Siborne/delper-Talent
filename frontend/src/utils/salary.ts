export function performanceFactor(score: number | null | undefined): number {
  if (score === null || score === undefined) {
    return 1.0
  }
  if (score >= 90) return 1.2
  if (score >= 80) return 1.1
  if (score >= 70) return 1.0
  if (score >= 60) return 0.8
  return 0.6
}

export function gradeOf(score: number | null | undefined): string {
  if (score === null || score === undefined) return 'B'
  if (score >= 90) return 'S'
  if (score >= 80) return 'A'
  if (score >= 70) return 'B'
  if (score >= 60) return 'C'
  return 'D'
}
