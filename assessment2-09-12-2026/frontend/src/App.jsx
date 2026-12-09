import React, { useState, useEffect } from "react";

const API_BASE = "http://localhost:8080/api";

export default function App() {
  const [activeTab, setActiveTab] = useState("doctors");

  // Module 1 State
  const [doctors, setDoctors] = useState([]);
  const [specFilter, setSpecFilter] = useState("");
  const [above600, setAbove600] = useState(false);
  const [sortOrder, setSortOrder] = useState("");
  const [patientSearchId, setPatientSearchId] = useState("");
  const [searchedPatient, setSearchedPatient] = useState(null);
  const [patientError, setPatientError] = useState("");

  // Module 2 State
  const [appointments, setAppointments] = useState([]);
  const [showTodayOnly, setShowTodayOnly] = useState(false);
  const [apptSearchId, setApptSearchId] = useState("");
  const [bookingForm, setBookingForm] = useState({
    patientId: "201",
    doctorId: "101",
    date: new Date().toISOString().split("T")[0],
    time: "10:30",
  });
  const [bookingFeedback, setBookingFeedback] = useState(null);

  // Module 3 State
  const [report, setReport] = useState(null);
  const [loadingAsync, setLoadingAsync] = useState(false);

  // Fetch Doctors whenever filters change
  useEffect(() => {
    const params = new URLSearchParams();
    if (specFilter) params.append("specialization", specFilter);
    if (above600) params.append("above600", "true");
    if (sortOrder) params.append("sort", sortOrder);

    fetch(`${API_BASE}/doctors?${params.toString()}`)
      .then((res) => res.json())
      .then(setDoctors)
      .catch(console.error);
  }, [specFilter, above600, sortOrder]);

  // Fetch Appointments
  const loadAppointments = async (today = showTodayOnly) => {
    const endpoint = today ? "/appointments/today" : "/appointments";
    const res = await fetch(`${API_BASE}${endpoint}`);
    const data = await res.json();
    setAppointments(data);
  };

  useEffect(() => {
    loadAppointments(showTodayOnly);
  }, [showTodayOnly]);

  // Search Patient by ID
  const handlePatientSearch = async (e) => {
    e.preventDefault();
    setPatientError("");
    setSearchedPatient(null);
    if (!patientSearchId.trim()) return;

    const res = await fetch(`${API_BASE}/patients/${patientSearchId.trim()}`);
    const data = await res.json();
    if (res.ok) setSearchedPatient(data);
    else setPatientError(data.error);
  };

  // Book Appointment
  const handleBookAppointment = async (e) => {
    e.preventDefault();
    setBookingFeedback(null);

    const res = await fetch(`${API_BASE}/appointments`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(bookingForm),
    });
    const data = await res.json();

    if (res.ok) {
      setBookingFeedback({
        type: "success",
        message: `Booked! ID #${data.appointmentId} | ${data.patientName} with ${data.doctorName} on ${data.appointmentDate} at ${data.appointmentTime} (₹${data.fee})`,
      });
      loadAppointments();
    } else {
      setBookingFeedback({ type: "error", message: data.error });
    }
  };

  // Cancel Appointment
  const handleCancel = async (id) => {
    const res = await fetch(`${API_BASE}/appointments/${id}/cancel`, {
      method: "PATCH",
    });
    if (res.ok) loadAppointments();
  };

  // Search Single Appointment
  const handleSearchAppointment = async (e) => {
    e.preventDefault();
    if (!apptSearchId.trim()) {
      loadAppointments();
      return;
    }
    const res = await fetch(`${API_BASE}/appointments/${apptSearchId.trim()}`);
    if (res.ok) {
      const item = await res.json();
      setAppointments([item]);
    } else {
      setAppointments([]);
    }
  };

  // Generate Report (Sync or Async)
  const fetchReport = async (isAsync = false) => {
    if (isAsync) setLoadingAsync(true);
    const endpoint = isAsync ? "/reports/async" : "/reports/sync";
    const res = await fetch(`${API_BASE}${endpoint}`);
    const data = await res.json();
    setReport(data);
    setLoadingAsync(false);
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-800 p-6 font-sans">
      <div className="max-w-6xl mx-auto">
        <header className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between border-b pb-4">
          <div>
            <h1 className="text-2xl font-bold text-teal-800">
              Smart Hospital Appointment System
            </h1>
            <p className="text-sm text-slate-500">
              Spring Boot 4 + React 19 Full-Stack Implementation
            </p>
          </div>
          <nav className="flex gap-2 mt-4 sm:mt-0">
            {[
              { id: "doctors", label: "1. Doctors & Patients" },
              { id: "appointments", label: "2. Appointments" },
              { id: "analytics", label: "3. Analytics & Async Report" },
            ].map((tab) => (
              <button
                key={tab.id}
                onClick={() => {
                  setActiveTab(tab.id);
                  if (tab.id === "analytics") fetchReport(false);
                }}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition ${
                  activeTab === tab.id
                    ? "bg-teal-700 text-white shadow"
                    : "bg-white text-slate-700 border hover:bg-slate-100"
                }`}
              >
                {tab.label}
              </button>
            ))}
          </nav>
        </header>

        {/* MODULE 1: DOCTORS & PATIENTS */}
        {activeTab === "doctors" && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="lg:col-span-2 bg-white p-5 rounded-xl shadow-sm border">
              <h2 className="text-lg font-semibold mb-4">Doctor Directory</h2>
              <div className="flex flex-wrap gap-3 mb-4">
                <input
                  type="text"
                  placeholder="Filter by Specialization..."
                  value={specFilter}
                  onChange={(e) => setSpecFilter(e.target.value)}
                  className="border rounded-lg px-3 py-1.5 text-sm flex-1"
                />
                <label className="flex items-center gap-2 text-sm bg-slate-100 px-3 py-1.5 rounded-lg cursor-pointer">
                  <input
                    type="checkbox"
                    checked={above600}
                    onChange={(e) => setAbove600(e.target.checked)}
                  />
                  Fee &gt; ₹600
                </label>
                <select
                  value={sortOrder}
                  onChange={(e) => setSortOrder(e.target.value)}
                  className="border rounded-lg px-3 py-1.5 text-sm"
                >
                  <option value="">Sort by Fee</option>
                  <option value="asc">Low to High</option>
                  <option value="desc">High to Low</option>
                </select>
              </div>

              <table className="w-full text-left border-collapse text-sm">
                <thead>
                  <tr className="border-b bg-slate-50 text-slate-600">
                    <th className="p-2.5">ID</th>
                    <th className="p-2.5">Doctor Name</th>
                    <th className="p-2.5">Specialization</th>
                    <th className="p-2.5">Consultation Fee</th>
                  </tr>
                </thead>
                <tbody>
                  {doctors.map((doc) => (
                    <tr key={doc.id} className="border-b hover:bg-slate-50">
                      <td className="p-2.5 font-mono">{doc.id}</td>
                      <td className="p-2.5 font-medium">{doc.name}</td>
                      <td className="p-2.5">{doc.specialization}</td>
                      <td className="p-2.5 font-semibold text-teal-700">
                        ₹{doc.fee}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="bg-white p-5 rounded-xl shadow-sm border h-fit">
              <h2 className="text-lg font-semibold mb-3">
                Search Patient by ID
              </h2>
              <p className="text-xs text-slate-500 mb-3">
                Predefined IDs: 201, 202, 203, 204
              </p>
              <form onSubmit={handlePatientSearch} className="flex gap-2 mb-4">
                <input
                  type="number"
                  placeholder="Enter Patient ID (e.g. 201)"
                  value={patientSearchId}
                  onChange={(e) => setPatientSearchId(e.target.value)}
                  className="border rounded-lg px-3 py-1.5 text-sm flex-1"
                />
                <button
                  type="submit"
                  className="bg-teal-700 text-white px-4 py-1.5 rounded-lg text-sm font-medium hover:bg-teal-800"
                >
                  Search
                </button>
              </form>

              {patientError && (
                <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">
                  {patientError}
                </div>
              )}

              {searchedPatient && (
                <div className="p-4 bg-teal-50 border border-teal-200 rounded-lg text-sm space-y-1">
                  <p>
                    <span className="font-semibold">Patient ID:</span>{" "}
                    {searchedPatient.id}
                  </p>
                  <p>
                    <span className="font-semibold">Name:</span>{" "}
                    {searchedPatient.name}
                  </p>
                  <p>
                    <span className="font-semibold">Age:</span>{" "}
                    {searchedPatient.age}
                  </p>
                  <p>
                    <span className="font-semibold">Contact:</span>{" "}
                    {searchedPatient.contact}
                  </p>
                </div>
              )}
            </div>
          </div>
        )}

        {/* MODULE 2: APPOINTMENT BOOKING */}
        {activeTab === "appointments" && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="bg-white p-5 rounded-xl shadow-sm border h-fit">
              <h2 className="text-lg font-semibold mb-4">Book Appointment</h2>
              <form onSubmit={handleBookAppointment} className="space-y-3 text-sm">
                <div>
                  <label className="block font-medium mb-1">Patient ID</label>
                  <input
                    type="text"
                    value={bookingForm.patientId}
                    onChange={(e) =>
                      setBookingForm({ ...bookingForm, patientId: e.target.value })
                    }
                    className="w-full border rounded-lg px-3 py-2"
                    placeholder="201"
                  />
                </div>
                <div>
                  <label className="block font-medium mb-1">Doctor ID</label>
                  <input
                    type="text"
                    value={bookingForm.doctorId}
                    onChange={(e) =>
                      setBookingForm({ ...bookingForm, doctorId: e.target.value })
                    }
                    className="w-full border rounded-lg px-3 py-2"
                    placeholder="101"
                  />
                </div>
                <div>
                  <label className="block font-medium mb-1">Date</label>
                  <input
                    type="date"
                    value={bookingForm.date}
                    onChange={(e) =>
                      setBookingForm({ ...bookingForm, date: e.target.value })
                    }
                    className="w-full border rounded-lg px-3 py-2"
                  />
                </div>
                <div>
                  <label className="block font-medium mb-1">Time</label>
                  <input
                    type="time"
                    value={bookingForm.time}
                    onChange={(e) =>
                      setBookingForm({ ...bookingForm, time: e.target.value })
                    }
                    className="w-full border rounded-lg px-3 py-2"
                  />
                </div>
                <button
                  type="submit"
                  className="w-full bg-teal-700 text-white py-2 rounded-lg font-medium hover:bg-teal-800"
                >
                  Confirm Booking
                </button>
              </form>

              {bookingFeedback && (
                <div
                  className={`mt-4 p-3 rounded-lg text-sm ${
                    bookingFeedback.type === "success"
                      ? "bg-emerald-50 text-emerald-800 border border-emerald-200"
                      : "bg-red-50 text-red-800 border border-red-200"
                  }`}
                >
                  {bookingFeedback.message}
                </div>
              )}
            </div>

            <div className="lg:col-span-2 bg-white p-5 rounded-xl shadow-sm border">
              <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
                <h2 className="text-lg font-semibold">Appointment Schedule</h2>
                <div className="flex gap-2">
                  <form onSubmit={handleSearchAppointment} className="flex gap-1">
                    <input
                      type="number"
                      placeholder="Appt ID (5001)"
                      value={apptSearchId}
                      onChange={(e) => setApptSearchId(e.target.value)}
                      className="border rounded-lg px-2.5 py-1 text-sm w-36"
                    />
                    <button
                      type="submit"
                      className="bg-slate-200 px-3 py-1 rounded-lg text-sm hover:bg-slate-300"
                    >
                      Find
                    </button>
                  </form>
                  <button
                    onClick={() => setShowTodayOnly(!showTodayOnly)}
                    className={`px-3 py-1 rounded-lg text-sm border ${
                      showTodayOnly
                        ? "bg-teal-700 text-white"
                        : "bg-white text-slate-700"
                    }`}
                  >
                    {showTodayOnly ? "Showing Today" : "Today's Only"}
                  </button>
                </div>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-sm">
                  <thead>
                    <tr className="border-b bg-slate-50 text-slate-600">
                      <th className="p-2">Appt ID</th>
                      <th className="p-2">Patient</th>
                      <th className="p-2">Doctor</th>
                      <th className="p-2">Date & Time</th>
                      <th className="p-2">Fee</th>
                      <th className="p-2">Status</th>
                      <th className="p-2">Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {appointments.length === 0 ? (
                      <tr>
                        <td colSpan="7" className="p-4 text-center text-slate-400">
                          No appointments found.
                        </td>
                      </tr>
                    ) : (
                      appointments.map((appt) => (
                        <tr key={appt.appointmentId} className="border-b">
                          <td className="p-2 font-mono">{appt.appointmentId}</td>
                          <td className="p-2">{appt.patientName}</td>
                          <td className="p-2">{appt.doctorName}</td>
                          <td className="p-2">
                            {appt.appointmentDate} {appt.appointmentTime}
                          </td>
                          <td className="p-2">₹{appt.fee}</td>
                          <td className="p-2">
                            <span
                              className={`px-2 py-0.5 rounded-full text-xs font-medium ${
                                appt.status === "BOOKED"
                                  ? "bg-emerald-100 text-emerald-800"
                                  : "bg-rose-100 text-rose-800"
                              }`}
                            >
                              {appt.status}
                            </span>
                          </td>
                          <td className="p-2">
                            {appt.status === "BOOKED" && (
                              <button
                                onClick={() => handleCancel(appt.appointmentId)}
                                className="text-xs text-rose-600 hover:underline font-medium"
                              >
                                Cancel
                              </button>
                            )}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* MODULE 3: ANALYTICS & ASYNC REPORT */}
        {activeTab === "analytics" && (
          <div className="space-y-6">
            <div className="flex gap-3">
              <button
                onClick={() => fetchReport(false)}
                className="bg-slate-800 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-slate-900"
              >
                Generate Hospital Report (Sync)
              </button>
              <button
                onClick={() => fetchReport(true)}
                disabled={loadingAsync}
                className="bg-teal-700 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-teal-800 disabled:opacity-50"
              >
                {loadingAsync
                  ? "Running CompletableFuture Tasks..."
                  : "Generate Async Report"}
              </button>
            </div>

            {report && (
              <>
                <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
                  <StatCard label="Total Appointments" value={report.totalAppointments} />
                  <StatCard label="Booked" value={report.bookedAppointments} />
                  <StatCard label="Cancelled" value={report.cancelledAppointments} />
                  <StatCard label="Total Revenue" value={`₹${report.totalRevenue}`} />
                  <StatCard label="Top Doctor" value={report.topDoctor} />
                </div>

                <div className="bg-slate-900 text-emerald-400 p-5 rounded-xl font-mono text-sm whitespace-pre overflow-x-auto shadow">
                  {report.generatedReportText}
                </div>
              </>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

function StatCard({ label, value }) {
  return (
    <div className="bg-white p-4 rounded-xl border shadow-sm">
      <p className="text-xs text-slate-500 uppercase tracking-wide">{label}</p>
      <p className="text-xl font-bold text-slate-800 mt-1">{value}</p>
    </div>
  );
}