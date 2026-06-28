import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axiosConfig";

function Dashboard() {
  const [accounts, setAccounts] = useState([]);
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const email = localStorage.getItem("email");
  const role = localStorage.getItem("role");

  useEffect(() => {
    const fetchAccounts = async () => {
      try {
        const response = await api.get("/accounts/my-accounts");
        setAccounts(response.data);
      } catch (err) {
        setError("Failed to load accounts");
      }
    };
    fetchAccounts();
  }, []);

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <div className="min-h-screen bg-slate-900 px-4 py-10">
      <div className="max-w-2xl mx-auto">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h2 className="text-2xl font-bold text-white">Welcome, {email}</h2>
            <span className="inline-block mt-1 text-xs font-medium px-2 py-1 rounded-full bg-blue-600/20 text-blue-400">
              {role}
            </span>
          </div>
          <button
            onClick={handleLogout}
            className="bg-slate-700 hover:bg-slate-600 text-white px-4 py-2 rounded-lg transition"
          >
            Logout
          </button>
        </div>

        <h3 className="text-lg font-semibold text-slate-300 mb-3">
          Your Accounts
        </h3>

        {error && <p className="text-red-400 mb-4">{error}</p>}

        {accounts.length === 0 && !error && (
          <p className="text-slate-400 mb-6">No accounts yet.</p>
        )}

        <div className="space-y-4 mb-6">
          {accounts.map((acc) => (
            <div
              key={acc.id}
              className="bg-slate-800 border border-slate-700 rounded-xl p-5"
            >
              <div className="flex justify-between items-start">
                <div>
                  <p className="text-slate-400 text-xs uppercase tracking-wide">
                    Account Number
                  </p>
                  <p className="text-white font-mono">{acc.accountNumber}</p>
                </div>
                <span
                  className={`text-xs font-medium px-2 py-1 rounded-full ${
                    acc.status === "ACTIVE"
                      ? "bg-green-600/20 text-green-400"
                      : "bg-red-600/20 text-red-400"
                  }`}
                >
                  {acc.status}
                </span>
              </div>
              <div className="flex justify-between items-end mt-4">
                <div>
                  <p className="text-slate-400 text-xs uppercase tracking-wide">
                    Type
                  </p>
                  <p className="text-slate-200">{acc.accountType}</p>
                </div>
                <div className="text-right">
                  <p className="text-slate-400 text-xs uppercase tracking-wide">
                    Balance
                  </p>
                  <p className="text-2xl font-bold text-white">
                    ₹{acc.balance}
                  </p>
                </div>
              </div>
            </div>
          ))}
        </div>

        <button
          onClick={() => navigate("/transfer")}
          className="w-full bg-blue-600 hover:bg-blue-700 text-white font-medium py-3 rounded-lg transition"
        >
          Transfer Money
        </button>
      </div>
    </div>
  );
}

export default Dashboard;