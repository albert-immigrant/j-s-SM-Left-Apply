import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const LeaveForm = () => {
  const [formData, setFormData] = useState({
    startDate: '',
    endDate: '',
    reason: '',
    l1Supervisor: '',
    l2Supervisor: '',
    leaveType: 'PUBLIC_HOLIDAY'
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const userData = JSON.parse(localStorage.getItem('user'));
      await api.post('/leaves', {
        ...formData,
        applicant: userData.username
      });
      navigate('/leaves');
    } catch (error) {
      setError(error.response?.data?.error || 'Failed to submit leave application');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h1>Apply for Leave</h1>
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Start Date</label>
            <input
              type="date"
              name="startDate"
              value={formData.startDate}
              onChange={handleChange}
              required
            />
          </div>
          <div className="form-group">
            <label>End Date</label>
            <input
              type="date"
              name="endDate"
              value={formData.endDate}
              onChange={handleChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Reason</label>
            <textarea
              name="reason"
              value={formData.reason}
              onChange={handleChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Leave Type</label>
            <select
              name="leaveType"
              value={formData.leaveType}
              onChange={handleChange}
              required
            >
              <option value="PUBLIC_HOLIDAY">公假</option>
              <option value="BEREAVEMENT">喪假</option>
              <option value="SICK">病假</option>
              <option value="PERSONAL">事假</option>
              <option value="WORK_INJURY">工傷假</option>
            </select>
          </div>
          <div className="form-group">
            <label>L1 Supervisor Username</label>
            <input
              type="text"
              name="l1Supervisor"
              value={formData.l1Supervisor}
              onChange={handleChange}
              required
            />
          </div>
          <div className="form-group">
            <label>L2 Supervisor Username</label>
            <input
              type="text"
              name="l2Supervisor"
              value={formData.l2Supervisor}
              onChange={handleChange}
              required
            />
          </div>
          {error && <div className="error">{error}</div>}
          <div style={{ display: 'flex', gap: '10px' }}>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Submitting...' : 'Submit'}
            </button>
            <button type="button" className="btn" onClick={() => navigate('/leaves')}>
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default LeaveForm;
