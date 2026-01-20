import React, { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const AuditList = () => {
  const { user } = useAuth();
  const [leaves, setLeaves] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedLeave, setSelectedLeave] = useState(null);
  const [action, setAction] = useState('pass');
  const [comment, setComment] = useState('');

  useEffect(() => {
    fetchLeaves();
  }, []);

  const fetchLeaves = async () => {
    try {
      let response;
      if (user.role === 'L1') {
        response = await api.get(`/leaves/l1/${user.username}`);
      } else if (user.role === 'L2') {
        response = await api.get(`/leaves/l2/${user.username}`);
      }
      setLeaves(response?.data || []);
    } catch (error) {
      console.error('Error fetching leaves:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAudit = async (leaveId) => {
    try {
      const level = user.role;
      await api.post(`/leaves/${leaveId}/audit/${level.toLowerCase()}`, {
        auditor: user.username,
        action: action,
        comment: comment
      });
      setSelectedLeave(null);
      setComment('');
      setAction('pass');
      fetchLeaves();
    } catch (error) {
      alert(error.response?.data?.error || 'Failed to submit audit');
    }
  };

  const getStatusBadge = (status) => {
    const statusMap = {
      APPLIED: { class: 'badge-pending', text: 'Applied' },
      L1_PENDING: { class: 'badge-pending', text: 'L1 Pending' },
      L2_PENDING: { class: 'badge-pending', text: 'L2 Pending' },
      APPROVED: { class: 'badge-approved', text: 'Approved' },
      REJECTED: { class: 'badge-rejected', text: 'Rejected' },
      CANCELLED: { class: 'badge-cancelled', text: 'Cancelled' },
      RETURNED_TO_USER: { class: 'badge-pending', text: 'Returned' },
      RETURNED_TO_L1: { class: 'badge-pending', text: 'Returned to L1' }
    };
    const statusInfo = statusMap[status] || { class: '', text: status };
    return <span className={`badge ${statusInfo.class}`}>{statusInfo.text}</span>;
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <h1>Leave Audit - {user.role} Supervisor</h1>
      
      {leaves.length === 0 ? (
        <div className="card">
          <p>No leaves pending for audit.</p>
        </div>
      ) : (
        <div className="card">
          <table className="table">
            <thead>
              <tr>
                <th>Applicant</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Days</th>
                <th>Reason</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {leaves.map((leave) => (
                <tr key={leave.id}>
                  <td>{leave.applicant}</td>
                  <td>{new Date(leave.startDate).toLocaleDateString()}</td>
                  <td>{new Date(leave.endDate).toLocaleDateString()}</td>
                  <td>{leave.days}</td>
                  <td>{leave.reason || '-'}</td>
                  <td>{getStatusBadge(leave.status)}</td>
                  <td>
                    <button
                      className="btn btn-primary"
                      onClick={() => setSelectedLeave(leave)}
                      style={{ padding: '4px 8px', fontSize: '12px' }}
                    >
                      Audit
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedLeave && (
        <div className="card" style={{ marginTop: '20px' }}>
          <h3>Audit Leave Application</h3>
          <div className="form-group">
            <label>Action</label>
            <select value={action} onChange={(e) => setAction(e.target.value)}>
              <option value="pass">Approve</option>
              <option value="reject">Reject</option>
              <option value="return">Return</option>
            </select>
          </div>
          <div className="form-group">
            <label>Comment</label>
            <textarea
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              placeholder="Enter your comment..."
            />
          </div>
          <div style={{ display: 'flex', gap: '10px' }}>
            <button
              className="btn btn-primary"
              onClick={() => handleAudit(selectedLeave.id)}
            >
              Submit
            </button>
            <button
              className="btn"
              onClick={() => {
                setSelectedLeave(null);
                setComment('');
                setAction('pass');
              }}
            >
              Cancel
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default AuditList;
