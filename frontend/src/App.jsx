import React, { useEffect, useMemo, useState } from "react";

const initialForm = {
  vehicleId: "",
  workOrderTypeId: "",
  items: [{ sparePartId: "", quantity: 1 }]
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
  const [workOrders, setWorkOrders] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [workOrderTypes, setWorkOrderTypes] = useState([]);
  const [spareParts, setSpareParts] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);
  const [auth, setAuth] = useState({
    username: "admin",
    password: "admin123"
  });
  const [token, setToken] = useState(() => localStorage.getItem("access_token"));

  const canSubmit = useMemo(() => {
    if (!form.vehicleId || !form.workOrderTypeId) return false;
    if (!Array.isArray(form.items) || form.items.length === 0) return false;
    return form.items.every((i) => i.sparePartId && Number(i.quantity) > 0);
  }, [form]);

  async function loadWorkOrders() {
    setLoading(true);
    setError(null);
    try {
      const data = await httpJson("/api/work-orders");
      setWorkOrders(data);
    } catch (e) {
      setError(e?.message ?? String(e));
    } finally {
      setLoading(false);
    }
  }

  async function loadCatalog() {
    setLoading(true);
    setError(null);
    try {
      const [v, t, p] = await Promise.all([
        httpJson("/api/catalog/vehicles"),
        httpJson("/api/catalog/work-order-types"),
        httpJson("/api/catalog/spare-parts")
      ]);
      setVehicles(v);
      setWorkOrderTypes(t);
      setSpareParts(p);
    } catch (e) {
      setError(e?.message ?? String(e));
    } finally {
      setLoading(false);
    }
  }

  async function createWorkOrder(e) {
    e.preventDefault();
    if (!canSubmit) return;

    setLoading(true);
    setError(null);
    try {
      await httpJson("/api/work-orders", { method: "POST", body: JSON.stringify(form) });
      setForm(initialForm);
      await loadWorkOrders();
      await loadCatalog();
    } catch (e) {
      setError(e?.message ?? String(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (!token) return;
    loadCatalog();
    loadWorkOrders();
  }, [token]);

  return (
    <div style={{ maxWidth: 980, margin: "40px auto", fontFamily: "system-ui, sans-serif" }}>
      <h1>Órdenes de Trabajo</h1>

      <p style={{ color: "#555" }}>
        Demo React (adaptador UI) consumiendo <code>/api/work-orders</code>.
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
                  await loadCatalog();
                  await loadWorkOrders();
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
        <h2>Crear OT</h2>
        <form onSubmit={createWorkOrder} style={{ display: "grid", gap: 12 }}>
          <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
            <Select
              label="Vehículo"
              value={form.vehicleId}
              onChange={(v) => setForm((p) => ({ ...p, vehicleId: v }))}
              options={vehicles.map((v) => ({
                value: v.id,
                label: `${v.plate}${v.active ? "" : " (inactivo)"}`
              }))}
            />
            <Select
              label="Tipo de OT"
              value={form.workOrderTypeId}
              onChange={(v) => setForm((p) => ({ ...p, workOrderTypeId: v }))}
              options={workOrderTypes.map((t) => ({
                value: t.id,
                label: `${t.name}${t.active ? "" : " (inactivo)"}`
              }))}
            />
          </div>

          <div style={{ display: "grid", gap: 10 }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <h3 style={{ margin: 0 }}>Repuestos</h3>
              <button
                type="button"
                disabled={loading}
                onClick={() =>
                  setForm((p) => ({
                    ...p,
                    items: [...p.items, { sparePartId: "", quantity: 1 }]
                  }))
                }
              >
                + Agregar
              </button>
            </div>

            {form.items.map((item, idx) => (
              <div
                key={idx}
                style={{ display: "grid", gridTemplateColumns: "1fr 140px 120px", gap: 12, alignItems: "end" }}
              >
                <Select
                  label="Repuesto"
                  value={item.sparePartId}
                  onChange={(v) =>
                    setForm((p) => ({
                      ...p,
                      items: p.items.map((it, i) => (i === idx ? { ...it, sparePartId: v } : it))
                    }))
                  }
                  options={spareParts.map((p) => ({
                    value: p.id,
                    label: `${p.sku} - ${p.name} (stock: ${p.stockQuantity})`
                  }))}
                />
                <NumberField
                  label="Cantidad"
                  value={item.quantity}
                  min={1}
                  onChange={(v) =>
                    setForm((p) => ({
                      ...p,
                      items: p.items.map((it, i) => (i === idx ? { ...it, quantity: v } : it))
                    }))
                  }
                />
                <button
                  type="button"
                  disabled={loading || form.items.length === 1}
                  onClick={() => setForm((p) => ({ ...p, items: p.items.filter((_, i) => i !== idx) }))}
                >
                  Quitar
                </button>
              </div>
            ))}
          </div>

          <button disabled={!canSubmit || loading || !token} style={{ width: 180, padding: 10 }}>
            {loading ? "Procesando..." : "Confirmar OT"}
          </button>
        </form>
      </section>

      <section style={{ marginTop: 32 }}>
        <h2>Listado</h2>
        <button onClick={loadWorkOrders} disabled={loading || !token} style={{ padding: 10 }}>
          {loading ? "Cargando..." : "Recargar"}
        </button>
        <div style={{ marginTop: 12, border: "1px solid #ddd", borderRadius: 8, overflow: "hidden" }}>
          <table width="100%" cellPadding="10" style={{ borderCollapse: "collapse" }}>
            <thead style={{ background: "#fafafa" }}>
              <tr>
                <th align="left">OT</th>
                <th align="left">Vehículo</th>
                <th align="left">Tipo</th>
                <th align="left">Estado</th>
                <th align="left">Total</th>
                <th align="left">Creada por</th>
              </tr>
            </thead>
            <tbody>
              {workOrders.map((o) => (
                <tr key={o.id} style={{ borderTop: "1px solid #eee" }}>
                  <td style={{ fontFamily: "ui-monospace, SFMono-Regular, Menlo, monospace" }}>{o.number}</td>
                  <td>{o.vehiclePlate}</td>
                  <td>{o.workOrderTypeName}</td>
                  <td>{o.status}</td>
                  <td>{String(o.totalCost ?? "")}</td>
                  <td>{o.createdBy}</td>
                </tr>
              ))}
              {workOrders.length === 0 ? (
                <tr>
                  <td colSpan={6} style={{ padding: 16, color: "#666" }}>
                    {token ? "Sin datos" : "Autentícate para ver datos"}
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

function NumberField({ label, value, onChange, min }) {
  return (
    <label style={{ display: "grid", gap: 6 }}>
      <span style={{ fontSize: 14, color: "#333" }}>{label}</span>
      <input
        type="number"
        min={min}
        value={value}
        onChange={(e) => onChange(Number(e.target.value))}
        style={{ padding: 10, borderRadius: 8, border: "1px solid #ccc" }}
      />
    </label>
  );
}

function Select({ label, value, onChange, options }) {
  return (
    <label style={{ display: "grid", gap: 6 }}>
      <span style={{ fontSize: 14, color: "#333" }}>{label}</span>
      <select
        value={value}
        onChange={(e) => onChange(e.target.value)}
        style={{ padding: 10, borderRadius: 8, border: "1px solid #ccc" }}
      >
        <option value="">Selecciona...</option>
        {options.map((o) => (
          <option key={o.value} value={o.value}>
            {o.label}
          </option>
        ))}
      </select>
    </label>
  );
}
