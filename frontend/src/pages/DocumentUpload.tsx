import { useState } from 'react'
import type { ChangeEvent } from 'react'

const MAX_SIZE_BYTES = 2 * 1024 * 1024
const ALLOWED_TYPES = ['application/pdf', 'image/jpeg', 'image/png']

function requiredDocuments(category: string): string[] {
  const documents = ['Marksheets', 'CET score card', 'Domicile certificate']

  if (category === 'EWS') {
    documents.push('EWS certificate')
  } else if (category !== '' && category !== 'OPEN') {
    documents.push('Caste certificate', 'Caste validity certificate')
  }

  return documents
}

function checkFile(file: File): string {
  if (!ALLOWED_TYPES.includes(file.type)) {
    return 'Choose a PDF, JPG or PNG file'
  }
  if (file.size > MAX_SIZE_BYTES) {
    return 'This file is over 2 MB. Choose a smaller one'
  }
  return ''
}

function DocumentUpload({ category }: { category: string }) {
  const [files, setFiles] = useState<Record<string, File | undefined>>({})
  const [errors, setErrors] = useState<Record<string, string>>({})

  function handleFile(documentName: string, event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0]
    if (!file) return

    const error = checkFile(file)
    setErrors({ ...errors, [documentName]: error })
    setFiles({ ...files, [documentName]: error ? undefined : file })
    if (error) event.target.value = ''
  }

  return (
    <section className="document-section">
      <h2>Documents</h2>
      <p>PDF, JPG or PNG, up to 2 MB each.</p>

      {requiredDocuments(category).map((documentName) => {
        const file = files[documentName]
        const error = errors[documentName]

        return (
          <div key={documentName}>
            <label htmlFor={documentName}>{documentName}</label>
            <input
              id={documentName}
              type="file"
              accept=".pdf,.jpg,.jpeg,.png"
              onChange={(event) => handleFile(documentName, event)}
            />
            {error && <p className="field-error">{error}</p>}
            {file && (
              <p className="document-selected">
                Selected: {file.name} ({Math.ceil(file.size / 1024)} KB)
              </p>
            )}
          </div>
        )
      })}
    </section>
  )
}

export default DocumentUpload