import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';

const TicketDetails = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const [ticket, setTicket] = useState(null);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [status, setStatus] = useState('');

  useEffect(() => {
    const fetchTicketData = async () => {
      try {
        const ticketRes = await api.get(`/tickets/${id}`);
        setTicket(ticketRes.data);
        setStatus(ticketRes.data.status);
        const commentsRes = await api.get(`/tickets/${id}/comments`);
        setComments(commentsRes.data);
      } catch (err) {
        console.error('Failed to fetch ticket details');
      }
    };
    fetchTicketData();
  }, [id]);

  const handleStatusChange = async (e) => {
    const newStatus = e.target.value;
    try {
      await api.patch(`/tickets/${id}`, { status: newStatus });
      setStatus(newStatus);
    } catch (err) {
      console.error('Failed to update status');
    }
  };

  const handleCommentSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await api.post(`/tickets/${id}/comments`, { content: newComment });
      setComments([...comments, res.data]);
      setNewComment('');
    } catch (err) {
      console.error('Failed to add comment');
    }
  };

  if (!ticket) return <div className="p-8">Loading...</div>;

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="bg-white shadow-md rounded-lg p-6 mb-8">
        <div className="flex justify-between items-start mb-4">
          <div>
            <h1 className="text-2xl font-bold mb-2">{ticket.title}</h1>
            <p className="text-gray-600 text-sm">Created on {new Date(ticket.createdAt).toLocaleString()}</p>
          </div>
          <div className="text-right">
            {(user.role === 'ROLE_AGENT' || user.role === 'ROLE_ADMIN') ? (
              <select 
                className="border rounded px-2 py-1"
                value={status}
                onChange={handleStatusChange}
              >
                <option value="OPEN">OPEN</option>
                <option value="IN_PROGRESS">IN PROGRESS</option>
                <option value="RESOLVED">RESOLVED</option>
                <option value="CLOSED">CLOSED</option>
              </select>
            ) : (
              <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm font-semibold">
                {status}
              </span>
            )}
          </div>
        </div>
        <div className="prose max-w-none border-t pt-4">
          <p>{ticket.description}</p>
        </div>
      </div>

      <div className="space-y-4 mb-8">
        <h2 className="text-xl font-bold">Comments</h2>
        {comments.map((comment) => (
          <div key={comment.id} className="bg-gray-50 p-4 rounded-lg border">
            <div className="flex justify-between mb-2">
              <span className="font-semibold text-sm">{comment.userName}</span>
              <span className="text-xs text-gray-500">{new Date(comment.createdAt).toLocaleString()}</span>
            </div>
            <p className="text-gray-700">{comment.content}</p>
          </div>
        ))}
      </div>

      <div className="bg-white shadow-md rounded-lg p-6">
        <h3 className="text-lg font-semibold mb-4">Add a Comment</h3>
        <form onSubmit={handleCommentSubmit}>
          <textarea
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 h-24 mb-4"
            placeholder="Type your message here..."
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
            required
          ></textarea>
          <button
            type="submit"
            className="bg-blue-600 text-white px-6 py-2 rounded-md hover:bg-blue-700 transition"
          >
            Post Comment
          </button>
        </form>
      </div>
    </div>
  );
};

export default TicketDetails;
