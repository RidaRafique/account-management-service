import { useState } from 'react';
import DeactivationActionModal from './DeactivationActionModal';

export default function ProfileDeactivationButton({
  entityType, // 'employee', 'client', 'account'
  entityName,
  onRequest, 
  status, 
  disabled = false,
}) {
  const [isModalOpen, setIsModalOpen] = useState(false);

  const isDeactivationPending = status && status.includes('DEACTIVATION_PENDING');

  if (isDeactivationPending) {
    return (
      <div className="alert alert-warning small mb-0" role="alert">
        ⏳ Deactivation request pending review
      </div>
    );
  }

  return (
    <>
      <button
        type="button"
        className="btn btn-sm btn-outline-danger"
        onClick={() => setIsModalOpen(true)}
        disabled={disabled}
      >
        Request deactivation
      </button>

      <DeactivationActionModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={`Deactivate ${entityType}`}
        entityName={entityName}
        actionType="request"
        onRequest={onRequest}
      />
    </>
  );
}
