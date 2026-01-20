import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const Dashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalLeaves: 0,
    pendingLeaves: 0,
    approvedLeaves: 0
  });

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      const response = await api.get(`/leaves/applicant/${user.username}`);
      const leaves = response.data;
      
      setStats({
        totalLeaves: leaves.length,
        pendingLeaves: leaves.filter(l => l.status === 'L1_PENDING' || l.status === 'L2_PENDING').length,
        approvedLeaves: leaves.filter(l => l.status === 'APPROVED').length
      });
    } catch (error) {
      console.error('Error fetching stats:', error);
    }
  };

  return (
    <div>
      <h1>Dashboard</h1>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '20px', marginTop: '20px' }}>
        <div className="card">
          <h3>Total Leaves</h3>
          <p style={{ fontSize: '32px', fontWeight: 'bold' }}>{stats.totalLeaves}</p>
        </div>
        <div className="card">
          <h3>Pending</h3>
          <p style={{ fontSize: '32px', fontWeight: 'bold', color: '#ffc107' }}>{stats.pendingLeaves}</p>
        </div>
        <div className="card">
          <h3>Approved</h3>
          <p style={{ fontSize: '32px', fontWeight: 'bold', color: '#28a745' }}>{stats.approvedLeaves}</p>
        </div>
      </div>
      <div style={{ marginTop: '30px' }}>
        <Link to="/leaves/new" className="btn btn-primary">Apply for Leave</Link>
      </div>
    </div>
  );
};

export default Dashboard;
