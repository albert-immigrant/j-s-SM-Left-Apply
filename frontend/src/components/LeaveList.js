import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const LeaveList = () => {
  const { user } = useAuth();
  const [leaves, setLeaves] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchLeaves();
  }, []);

  const fetchLeaves = async () => {
    try {
      const response = await api.get(`/leaves/applicant/${user.username}`);
      setLeaves(response.data);
    } catch (error) {
      console.error('Error fetching leaves:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this leave?')) {
      return;
    }

    try {
      await api.post(`/leaves/${id}/cancel?applicant=${user.username}`);
      fetchLeaves();
    } catch (error) {
      alert(error.response?.data?.error || 'Failed to cancel leave');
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
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h1>My Leaves</h1>
        <Link to="/leaves/new" className="btn btn-primary">Apply for Leave</Link>
      </div>
      
      {leaves.length === 0 ? (
        <div className="card">
          <p>No leave applications found.</p>
        </div>
      ) : (
        <div className="card">
          <table className="table">
            <thead>
              <tr>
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
                  <td>{new Date(leave.startDate).toLocaleDateString()}</td>
                  <td>{new Date(leave.endDate).toLocaleDateString()}</td>
                  <td>{leave.days}</td>
                  <td>{leave.reason || '-'}</td>
                  <td>{getStatusBadge(leave.status)}</td>
                  <td>
                    {(leave.status === 'APPLIED' || leave.status === 'L1_PENDING') && (
                      <button
                        className="btn btn-danger"
                        onClick={() => handleCancel(leave.id)}
                        style={{ padding: '4px 8px', fontSize: '12px' }}
                      >
                        Cancel
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default LeaveList;
