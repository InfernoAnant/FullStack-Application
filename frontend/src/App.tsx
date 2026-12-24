import { useState } from 'react'
import type { Application } from './api/applications'
import ApplicationForm from './pages/ApplicationForm'
import ApplicationStatus from './pages/ApplicationStatus'
import TemporaryLogin from './pages/TemporaryLogin'

function App() {
  const [email, setEmail] = useState('')
  const [application, setApplication] = useState<Application | null>(null)

  if (!email) return <TemporaryLogin onLogin={setEmail} />
  if (!application) return <ApplicationForm loginEmail={email} onSubmitted={setApplication} />
  return <ApplicationStatus application={application} />
}

export default App