import { useState } from 'react';
import LoadingButton from './LoadingButton';

export default function DecisionActions({ onDecide, disabled }) {
  const [remarks, setRemarks] = useState('');
  const [pending, setPending] = useState(null); // 'APPROVED' | 'REJECTED' | null

  async function handle(decision) {
    setPending(decision);
    try {
      await onDecide({ decision, remarks });
      setRemarks('');
    } finally {
      setPending(null);
    }
  }

  return (
    <div className="d-flex gap-2 align-items-center flex-wrap">
      <input
        type="text"
        className="form-control form-control-sm"
        style={{ maxWidth: 150 }}
        placeholder="Remarks (optional)"
        value={remarks}
        onChange={(e) => setRemarks(e.target.value)}
        disabled={disabled || pending !== null}
      />
      <LoadingButton
        className="btn btn-approve btn-sm"
        loading={pending === 'APPROVED'}
        disabled={disabled || pending === 'REJECTED'}
        onClick={() => handle('APPROVED')}
      >
        Approve
      </LoadingButton>
      <LoadingButton
        className="btn btn-reject btn-sm"
        loading={pending === 'REJECTED'}
        disabled={disabled || pending === 'APPROVED'}
        onClick={() => handle('REJECTED')}
      >
        Reject
      </LoadingButton>
    </div>
  );
}
