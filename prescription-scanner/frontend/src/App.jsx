import { useEffect, useState } from 'react';
import { scanPrescription } from './api.js';

const FIELDS = [
  ['patient_name', 'Patient name'],
  ['medication', 'Medication'],
  ['dosage', 'Dosage'],
  ['frequency', 'Frequency'],
];
const MAX_BYTES = 10 * 1024 * 1024;

export default function App() {
  const [preview, setPreview] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => () => { if (preview) URL.revokeObjectURL(preview); }, [preview]);

  async function handleFile(file) {
    if (!file || busy) return;
    setError('');
    if (!['image/jpeg', 'image/png'].includes(file.type)) return setError('Choose a JPG or PNG image.');
    if (file.size > MAX_BYTES) return setError('That image is over 10 MB. Choose a smaller one.');

    setPreview(URL.createObjectURL(file));
    setBusy(true);
    try {
      setResult(await scanPrescription(file));
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  function reset() {
    setResult(null);
    setPreview('');
    setError('');
  }

  return (
    <>
      <header>+ PresScan</header>
      <main>
        <section>
          <h1>{result ? 'Scan result' : 'Your prescription, typed out'}</h1>
          {result ? (
            <img className="preview" src={preview} alt="The prescription you uploaded" />
          ) : (
            <>
              <p className="lead">Upload a photo of a prescription to read its details.</p>
              <ol>
                <li>Upload a clear photo</li>
                <li>Wait while it is read</li>
                <li>Check the details</li>
              </ol>
            </>
          )}
        </section>

        <section aria-live="polite">
          {result ? (
            <>
              <dl>
                {FIELDS.map(([key, label]) => (
                  <div key={key}>
                    <dt>{label}</dt>
                    <dd>{result[key] ? String(result[key]) : 'Not found'}</dd>
                  </div>
                ))}
              </dl>
              <p className="warning">Check every value against the original prescription before use.</p>
              <button onClick={reset}>Scan another</button>
            </>
          ) : (
            <div
              className="drop"
              onDragOver={(e) => e.preventDefault()}
              onDrop={(e) => { e.preventDefault(); handleFile(e.dataTransfer.files[0]); }}
            >
              <strong>{busy ? 'Reading your prescription…' : 'Drop a prescription image here'}</strong>
              <span>JPG or PNG, up to 10 MB</span>
              <label className={busy ? 'button disabled' : 'button'}>
                Choose image
                <input
                  type="file"
                  accept="image/jpeg,image/png"
                  disabled={busy}
                  onChange={(e) => { handleFile(e.target.files[0]); e.target.value = ''; }}
                />
              </label>
              {error && <p className="error" role="alert">{error}</p>}
            </div>
          )}
        </section>
      </main>
    </>
  );
}