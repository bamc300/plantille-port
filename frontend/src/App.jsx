import React, { useEffect, useMemo, useState } from "react";

const initialForm = {
  customerReference: "",
  originCity: "",
  originAddressLine: "",
  destinationCity: "",
  destinationAddressLine: ""
};

async function httpJson(url, options) {
  const token = localStorage.getItem("access_token");
  const { noAuth, headers, ...fetchOptions } = options ?? {};
  const response = await fetch(url, {
    headers: {
      "Content-Type": "application/json",
      ...(!noAuth && token ? { Authorization: `Bearer ${token}` } : {}),
      ...(headers ?? {})
    },
    ...fetchOptions
  });

  if (!response.ok) {
    const body = await response.text();
    throw new Error(`HTTP ${response.status}: ${body || response.statusText}`);
  }

  if (response.status === 204) return null;
  return response.json();
}

export default function App() {
  const [orders, setOrders] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);
  const [auth, setAuth] = useState({
    username: "admin",
    password: "admin123"
  });
  const [token, setToken] = useState(() => localStorage.getItem("access_token"));

  const canSubmit = useMemo(() => {
    return Object.values(form).every((v) => String(v).trim().length > 0);
  }, [form]);

  async function loadOrders() {
    setLoading(true);
    setError(null);
    try {
      const data = await httpJson("/api/orders");
      setOrders(data);
    } catch (e) {
      setError(e?.message ?? String(e));
    } finally {
      setLoading(false);
    }
  }

  async function createOrder(e) {
    e.preventDefault();
    if (!canSubmit) return;

    setLoading(true);
    setError(null);
    try {
      await httpJson("/api/orders", { method: "POST", body: JSON.stringify(form) });
      setForm(initialForm);
      await loadOrders();
    } catch (e) {
      setError(e?.message ?? String(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadOrders();
  }, []);

  return (
    <div style={{ maxWidth: 980, margin: "40px auto", fontFamily: "system-ui, sans-serif" }}>
      <h1>Órdenes de Transporte</h1>

      <p style={{ color: "#555" }}>
        Demo React (adaptador UI) consumiendo <code>/api/orders</code>.
      </p>

      <section style={{ marginTop: 16 }}>
        <h2>Autenticación</h2>
        <div style={{ display: "grid", gap: 10, alignItems: "start" }}>
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
            <Field
              label="Usuario"
              value={auth.username}
              onChange={(v) => setAuth((p) => ({ ...p, username: v }))}
            />
            <Field
              label="Password"
              value={auth.password}
              onChange={(v) => setAuth((p) => ({ ...p, password: v }))}
            />
          </div>
          <div style={{ display: "flex", gap: 12 }}>
            <button
              disabled={loading}
              style={{ padding: 10, width: 140 }}
              onClick={async () => {
                setLoading(true);
                setError(null);
                try {
                  const result = await httpJson("/api/auth/token", {
                    method: "POST",
                    body: JSON.stringify(auth),
                    noAuth: true
                  });
                  localStorage.setItem("access_token", result.accessToken);
                  setToken(result.accessToken);
                  await loadOrders();
                } catch (e) {
                  setError(e?.message ?? String(e));
                } finally {
                  setLoading(false);
                }
              }}
            >
              {loading ? "..." : "Login"}
            </button>
            <button
              disabled={loading}
              style={{ padding: 10, width: 140 }}
              onClick={() => {
                localStorage.removeItem("access_token");
                setToken(null);
              }}
            >
              Logout
            </button>
            <div style={{ alignSelf: "center", color: "#555" }}>
              Token:{" "}
              <span style={{ fontFamily: "ui-monospace, SFMono-Regular, Menlo, monospace" }}>
                {token ? `${token.slice(0, 16)}...` : "no"}
              </span>
            </div>
          </div>
        </div>
      </section>

      {error ? (
        <div style={{ background: "#fee", border: "1px solid #fbb", padding: 12, borderRadius: 8 }}>
          <strong>Error:</strong> {error}
        </div>
      ) : null}

      <section style={{ marginTop: 24 }}>
        <h2>Crear orden</h2>
        <form onSubmit={createOrder} style={{ display: "grid", gap: 12 }}>
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
            <Field
              label="Referencia cliente"
              value={form.customerReference}
              onChange={(v) => setForm((p) => ({ ...p, customerReference: v }))}
            />
            <div />
          </div>

          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
            <Field
              label="Ciudad origen"
              value={form.originCity}
              onChange={(v) => setForm((p) => ({ ...p, originCity: v }))}
            />
            <Field
              label="Dirección origen"
              value={form.originAddressLine}
              onChange={(v) => setForm((p) => ({ ...p, originAddressLine: v }))}
            />
          </div>

          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
            <Field
              label="Ciudad destino"
              value={form.destinationCity}
              onChange={(v) => setForm((p) => ({ ...p, destinationCity: v }))}
            />
            <Field
              label="Dirección destino"
              value={form.destinationAddressLine}
              onChange={(v) => setForm((p) => ({ ...p, destinationAddressLine: v }))}
            />
          </div>

          <button disabled={!canSubmit || loading} style={{ width: 160, padding: 10 }}>
            {loading ? "Procesando..." : "Crear"}
          </button>
        </form>
      </section>

      <section style={{ marginTop: 32 }}>
        <h2>Listado</h2>
        <button onClick={loadOrders} disabled={loading} style={{ padding: 10 }}>
          {loading ? "Cargando..." : "Recargar"}
        </button>
        <div style={{ marginTop: 12, border: "1px solid #ddd", borderRadius: 8, overflow: "hidden" }}>
          <table width="100%" cellPadding="10" style={{ borderCollapse: "collapse" }}>
            <thead style={{ background: "#fafafa" }}>
              <tr>
                <th align="left">ID</th>
                <th align="left">Referencia</th>
                <th align="left">Origen</th>
                <th align="left">Destino</th>
                <th align="left">Estado</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((o) => (
                <tr key={o.id} style={{ borderTop: "1px solid #eee" }}>
                  <td style={{ fontFamily: "ui-monospace, SFMono-Regular, Menlo, monospace" }}>{o.id}</td>
                  <td>{o.customerReference}</td>
                  <td>{o.originCity}</td>
                  <td>{o.destinationCity}</td>
                  <td>{o.status}</td>
                </tr>
              ))}
              {orders.length === 0 ? (
                <tr>
                  <td colSpan={5} style={{ padding: 16, color: "#666" }}>
                    Sin datos
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}

function Field({ label, value, onChange }) {
  return (
    <label style={{ display: "grid", gap: 6 }}>
      <span style={{ fontSize: 14, color: "#333" }}>{label}</span>
      <input
        value={value}
        onChange={(e) => onChange(e.target.value)}
        style={{ padding: 10, borderRadius: 8, border: "1px solid #ccc" }}
      />
    </label>
  );
}
