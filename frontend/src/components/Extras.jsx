import { useCallback, useEffect, useState } from 'react';
import axiosClient from '../api/Axios';

const motivo = (e) => {
  const d = e.response?.data;
  return (typeof d === 'string' && d) || d?.error || d?.message || 'No se pudo completar la acción.';
};
const plata = (n) => `$${Number(n).toLocaleString('es-CL')}`;
const boton = 'border border-gray-300 rounded-lg px-3 py-1 text-sm cursor-pointer';

function useLista(url) {
  const [lista, setLista] = useState([]);
  const [aviso, setAviso] = useState('');
  const cargar = useCallback(
    () => axiosClient.get(url).then((r) => setLista(r.data)).catch((e) => setAviso(motivo(e))),
    [url]
  );
  useEffect(() => { cargar(); }, [cargar]);
  const hacer = async (accion) => {
    setAviso('');
    try { await accion(); await cargar(); } catch (e) { setAviso(motivo(e)); }
  };
  return { lista, aviso, hacer };
}

function FormTarifas({ id }) {
  const { lista, aviso, hacer } = useLista(`/alojamientos/${id}/tarifas`);
  const [f, setF] = useState({ fechaInicio: '', fechaFin: '', precioNoche: '' });
  const crear = (e) => {
    e.preventDefault();
    hacer(() => axiosClient.post(`/alojamientos/${id}/tarifas`, f));
  };
  return (
    <div className="mt-2 rounded-xl border border-gray-200 bg-gray-50 p-3 text-sm space-y-3">
      {lista.length === 0 && <p className="text-gray-500">Todavía no hay tarifas de temporada.</p>}
      {lista.map((t) => (
        <div key={t.id} className="flex justify-between gap-2 rounded-lg bg-white border border-gray-100 px-3 py-2">
          <span className="text-gray-600">{t.fechaInicio} a {t.fechaFin}</span>
          <strong className="text-gray-900">{plata(t.precioNoche)}</strong>
        </div>
      ))}
      <form onSubmit={crear} className="grid grid-cols-2 gap-2">
        {[['fechaInicio', 'date', 'Desde'], ['fechaFin', 'date', 'Hasta'], ['precioNoche', 'number', 'Precio por noche']].map(([k, tipo, txt]) => (
          <label key={k} className={`text-xs font-semibold text-gray-700 ${k === 'precioNoche' ? 'col-span-2' : ''}`}>
            {txt}
            <input required min="1" type={tipo} value={f[k]} onChange={(e) => setF({ ...f, [k]: e.target.value })}
              className="mt-1 w-full min-w-0 rounded-lg border border-gray-300 bg-white px-2 py-2 text-sm font-normal focus:ring-2 focus:ring-rose-500 outline-none" />
          </label>
        ))}
        <button className="col-span-2 rounded-xl bg-rose-600 py-2 font-semibold text-white hover:bg-rose-700 cursor-pointer">Agregar tarifa</button>
      </form>
      {aviso && <p className="text-red-600">{aviso}</p>}
    </div>
  );
}

export function Tarifas({ id }) {
  const [abierto, setAbierto] = useState(false);
  return (
    <div className="my-2">
      <button type="button" onClick={() => setAbierto(!abierto)} aria-expanded={abierto} className="w-full rounded-xl border border-rose-200 bg-rose-50 py-2 text-sm font-semibold text-rose-700 hover:bg-rose-100 cursor-pointer">
        {abierto ? 'Cerrar tarifas' : 'Tarifas por temporada'}
      </button>
      {abierto && <FormTarifas id={id} />}
    </div>
  );
}

function ListaPagos({ id }) {
  const { lista, aviso } = useLista(`/pago/reserva/${id}`);
  return (
    <div className="text-sm">
      {lista.map((p) => <p key={p.id}>{p.tipo}: {plata(p.monto)}, {new Date(p.fechaPago).toLocaleDateString('es-CL')}</p>)}
      {aviso && <p className="text-red-600">{aviso}</p>}
    </div>
  );
}

export function Pagos({ id }) {
  const [abierto, setAbierto] = useState(false);
  return (
    <div className="my-2">
      <button type="button" onClick={() => setAbierto(!abierto)} className="underline text-sm">Ver pagos</button>
      {abierto && <ListaPagos id={id} />}
    </div>
  );
}

export function MisResenas() {
  const { lista, aviso, hacer } = useLista('/resenas/misresenas');
  return (
    <section className="max-w-7xl mx-auto px-4 py-6">
      <h2 className="text-xl font-bold mb-3">Mis reseñas</h2>
      {aviso && <p className="text-red-600 text-sm">{aviso}</p>}
      {lista.map((r) => (
        <div key={r.id} className="flex justify-between gap-3 border-b py-2 text-sm">
          <span>{r.calificacion}/5: {r.comentario}</span>
          <button className={boton} onClick={() => window.confirm('¿Eliminar esta reseña?') && hacer(() => axiosClient.delete(`/resenas/${r.id}`))}>Eliminar</button>
        </div>
      ))}
    </section>
  );
}

export function TodasReservas() {
  const { lista, aviso } = useLista('/reservas/admin');
  return (
    <section className="mt-8">
      <h2 className="text-lg font-bold mb-3">Todas las reservas ({lista.length})</h2>
      {aviso && <p className="text-red-600 text-sm">{aviso}</p>}
      <div className="overflow-auto max-h-96">
        <table className="w-full text-sm text-left">
          <thead><tr><th>Reserva</th><th>Alojamiento</th><th>Llegada</th><th>Salida</th><th>Total</th><th>Estado</th></tr></thead>
          <tbody>
            {lista.map((r) => (
              <tr key={r.id} className="border-t"><td>{r.id}</td><td>{r.alojamientoId}</td><td>{r.fechaCheckin}</td><td>{r.fechaCheckout}</td><td>{plata(r.total)}</td><td>{r.estado}</td></tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

export function Catalogo({ titulo, url }) {
  const { lista, aviso, hacer } = useLista(url);
  const editar = (item) => {
    const nombre = window.prompt('Nombre', item.nombre);
    if (!nombre) return;
    let descripcion = item.descripcion;
    if (descripcion !== undefined) {
      descripcion = window.prompt('Descripción', descripcion ?? '');
      if (descripcion === null) return;
    }
    hacer(() => axiosClient.put(`${url}/${item.id}`, { nombre, descripcion }));
  };
  return (
    <section className="bg-white p-4 rounded-xl border border-gray-200">
      <h2 className="font-semibold mb-2">{titulo}</h2>
      {aviso && <p className="text-red-600 text-sm">{aviso}</p>}
      {lista.map((item) => (
        <div key={item.id} className="flex items-center gap-2 border-t py-1 text-sm">
          <span className="flex-1">{item.nombre}</span>
          <button className={boton} onClick={() => editar(item)}>Editar</button>
          <button className={boton} onClick={() => window.confirm(`¿Eliminar ${item.nombre}?`) && hacer(() => axiosClient.delete(`${url}/${item.id}`))}>Eliminar</button>
        </div>
      ))}
    </section>
  );
}
