import request from './request.js';

export const getDashboardSummary = () => request.get('/dashboard/summary');