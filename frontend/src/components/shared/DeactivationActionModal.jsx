import { useState } from 'react';
import LoadingButton from './LoadingButton';
import { ErrorAlert, SuccessAlert } from './Alerts';

export default function DeactivationActionModal({
  isOpen,
  onClose,
  title,
  entityName,
  actionType, // 'request' | 'decide' | 'direct'
  onApprove, 
  onReject, 
  onRequest, 
  onDirectDeactivate, 
  loading = false,
  error = '',
}) {
  const [remarks, setRemarks] = useState('');
  const [localError, setLocalError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const displayError = error || localError;
  const isLoading = loading || isSubmitting;

  async function handleApprove() {
    setLocalError('');
    setIsSubmitting(true);
    try {
      await onApprove(remarks);
      setRemarks('');
      setTimeout(() => {
        onClose();
      }, 500);
    } catch (err) {
      setLocalError(err.message || 'Failed to approve deactivation');
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleReject() {
    setLocalError('');
    setIsSubmitting(true);
    try {
      await onReject(remarks);
      setRemarks('');
      setTimeout(() => {
        onClose();
      }, 500);
    } catch (err) {
      setLocalError(err.message || 'Failed to reject deactivation');
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleRequest() {
    setLocalError('');
    setIsSubmitting(true);
    try {
      await onRequest(remarks);
      setRemarks('');
      setTimeout(() => {
        onClose();
      }, 500);
    } catch (err) {
      setLocalError(err.message || 'Failed to request deactivation');
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleDirectDeactivate() {
    setLocalError('');
    setIsSubmitting(true);
    try {
      await onDirectDeactivate(remarks);
      setRemarks('');
      setTimeout(() => {
        onClose();
      }, 500);
    } catch (err) {
      setLocalError(err.message || 'Failed to deactivate');
    } finally {
      setIsSubmitting(false);
    }
  }

  if (!isOpen) return null;

  const isDecide = actionType === 'decide';

  return (
    <div
      className="modal d-block"
      style={{ backgroundColor: 'rgba(0, 0, 0, 0.5)' }}
      onClick={(e) => e.target === e.currentTarget && !isLoading && onClose()}
    >
      <div className="modal-dialog">
        <div className="modal-content">
          <div className="modal-header">
            <h5 className="modal-title">{title}</h5>
            <button type="button" className="btn-close" onClick={onClose} disabled={isLoading} />
          </div>

          <div className="modal-body">
            <ErrorAlert message={displayError} />

            <p className="text-muted small mb-3">
              {isDecide
                ? `Approve or reject the deactivation request for ${entityName}. This action is final.`
                : `You are deactivating ${entityName}. This action bypasses the normal maker-checker approval flow and takes effect immediately.`}
            </p>

            <div>
              <label className="form-label small fw-semibold">
                {isDecide ? 'Decision remarks (optional)' : 'Reason (optional)'}
              </label>
              <textarea
                className="form-control"
                rows={3}
                placeholder="Enter any comments or reason for this decision…"
                value={remarks}
                onChange={(e) => setRemarks(e.target.value)}
                disabled={isLoading}
              />
            </div>
          </div>

          <div className="modal-footer">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={onClose}
              disabled={isLoading}
            >
              Cancel
            </button>

            {isDecide ? (
              <>
                <LoadingButton
                  type="button"
                  className="btn btn-danger"
                  loading={isLoading}
                  onClick={handleReject}
                >
                  Reject
                </LoadingButton>
                <LoadingButton
                  type="button"
                  className="btn btn-accent"
                  loading={isLoading}
                  onClick={handleApprove}
                >
                  Approve
                </LoadingButton>
              </>
            ) : actionType === 'direct' ? (
              <LoadingButton
                type="button"
                className="btn btn-danger"
                loading={isLoading}
                onClick={handleDirectDeactivate}
              >
                Deactivate
              </LoadingButton>
            ) : (
              <LoadingButton
                type="button"
                className="btn btn-accent"
                loading={isLoading}
                onClick={handleRequest}
              >
                Request deactivation
              </LoadingButton>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
