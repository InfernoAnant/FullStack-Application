const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export type Application = {
  applicationId: number
  applicationNo: string
  applicantName: string
  category: string
  status: string
}

export type UploadedDocument = {
  docId: number
  docType: string
  status: 'PENDING' | 'VERIFIED' | 'REJECTED'
  rejectionReason: string | null
}

export type ApplicationDetails = {
  name: string
  dob: string
  mobile: string
  email: string
  cetRollNo: string
  category: string
}

// Kept in memory only, so refreshing the page logs the person out
let accessToken = ''

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`)

  let response: Response
  try {
    response = await fetch(`${API_URL}/api/v1${path}`, { ...options, headers })
  } catch {
    throw new Error('Cannot reach the server. Is the backend running?')
  }

  const body = await response.json().catch(() => null)
  if (!response.ok) {
    throw new Error(body?.message ?? body?.error ?? 'Something went wrong. Please try again')
  }
  return body.payload
}

function postJson<T>(path: string, data: unknown): Promise<T> {
  return request<T>(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
}

export async function login(email: string, password: string): Promise<void> {
  accessToken = ''
  const result = await postJson<{ accessToken: string }>('/auth/login', { email, password })
  accessToken = result.accessToken
}

export function submitApplication(details: ApplicationDetails): Promise<Application> {
  return postJson<Application>('/applications', details)
}

export function uploadDocument(applicationId: number, docType: string, file: File): Promise<UploadedDocument> {
  const data = new FormData()
  data.append('docType', docType)
  data.append('file', file)
  return request<UploadedDocument>(`/applications/${applicationId}/documents`, { method: 'POST', body: data })
}

export function listDocuments(applicationId: number): Promise<UploadedDocument[]> {
  return request<UploadedDocument[]>(`/applications/${applicationId}/documents`)
}