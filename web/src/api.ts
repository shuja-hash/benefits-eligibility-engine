import type { Determination, DeterminationRequest, Explanation, Notice } from './types'

async function readJson<T>(res: Response): Promise<T> {
  if (!res.ok) {
    let message = `${res.status} ${res.statusText}`
    try {
      const problem = await res.json()
      if (problem?.detail) message = problem.detail
    } catch {
      // body was not JSON; keep the status text
    }
    throw new Error(message)
  }
  return (await res.json()) as T
}

export async function createDetermination(request: DeterminationRequest): Promise<Determination> {
  const res = await fetch('/api/determinations', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  })
  return readJson<Determination>(res)
}

export async function listRecent(limit = 20): Promise<Determination[]> {
  const res = await fetch(`/api/determinations?limit=${limit}`)
  return readJson<Determination[]>(res)
}

/** Returns null while the notice service has not created a notice yet. */
export async function getNotice(determinationId: string): Promise<Notice | null> {
  const res = await fetch(`/api/determinations/${determinationId}/notice`)
  if (res.status === 404) return null
  return readJson<Notice>(res)
}

export async function getExplanation(determinationId: string): Promise<Explanation> {
  const res = await fetch(`/api/determinations/${determinationId}/explanation`)
  return readJson<Explanation>(res)
}
