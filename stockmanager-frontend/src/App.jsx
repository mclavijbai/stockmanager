import { useEffect, useState } from 'react';

const API_URL = 'http://localhost:8080/api/categories';

function App() {
  const [categories, setCategories] = useState([]);
  const [name, setName] = useState('');
  const [parentId, setParentId] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');

  const loadCategories = async () => {
    try {
      const res = await fetch(API_URL);
      const data = await res.json();
      setCategories(data);
    } catch {
      setError('No se pudo conectar con el backend en el puerto 8080');
    }
  };

  useEffect(() => {
    loadCategories();
  }, []);

  const resetForm = () => {
    setName('');
    setParentId('');
    setEditingId(null);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const payload = {
      name,
      parentId: parentId ? Number(parentId) : null,
    };

    const url = editingId ? `${API_URL}/${editingId}` : API_URL;
    const method = editingId ? 'PUT' : 'POST';

    const res = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });

    if (!res.ok) {
      const errData = await res.json();
      setError(errData.message || 'Error al guardar la categoría');
      return;
    }

    resetForm();
    loadCategories();
  };

  const handleEdit = (cat) => {
    setEditingId(cat.id);
    setName(cat.name);
    setParentId(cat.parentId ? String(cat.parentId) : '');
    setError('');
  };

  const handleDelete = async (id) => {
    setError('');
    const res = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
    if (!res.ok) {
      const errData = await res.json();
      setError(errData.message || 'No se pudo eliminar la categoría');
      return;
    }
    if (editingId === id) {
      resetForm();
    }
    loadCategories();
  };

  const renderPath = (fullPath) => {
    const parts = fullPath.split(' > ');
    if (parts.length === 1) {
      return <strong>{parts[0]}</strong>;
    }
    const last = parts.pop();
    return (
      <>
        <span style={{ color: '#666' }}>{parts.join(' > ')} &gt; </span>
        <strong>{last}</strong>
      </>
    );
  };

  return (
    <div style={{ maxWidth: '750px', margin: '2rem auto', fontFamily: 'sans-serif' }}>
      <h1>StockManager - Categorías</h1>

      <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '8px', marginBottom: '1rem' }}>
        <input
          type="text"
          placeholder="Nombre (ej. Electronica)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          required
          style={{ padding: '6px', flex: 1 }}
        />

        <select
          value={parentId}
          onChange={(e) => setParentId(e.target.value)}
          style={{ padding: '6px' }}
        >
          <option value="">-- Categoría principal --</option>
          {categories
            .filter((cat) => cat.id !== editingId)
            .map((cat) => (
              <option key={cat.id} value={cat.id}>
                {cat.fullPath}
              </option>
            ))}
        </select>

        <button type="submit" style={{ padding: '6px 12px', cursor: 'pointer' }}>
          {editingId ? 'Guardar cambios' : 'Añadir'}
        </button>

        {editingId && (
          <button
            type="button"
            onClick={resetForm}
            style={{ padding: '6px 12px', cursor: 'pointer' }}
          >
            Cancelar
          </button>
        )}
      </form>

      {error && <p style={{ color: 'red' }}>{error}</p>}

      <ul style={{ listStyle: 'none', padding: 0 }}>
        {categories.map((cat) => (
          <li
            key={cat.id}
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              padding: '8px 12px',
              borderBottom: '1px solid #ddd',
              backgroundColor: editingId === cat.id ? '#f5f8ff' : 'transparent',
            }}
          >
            <span>{renderPath(cat.fullPath)}</span>

            <div style={{ display: 'flex', gap: '6px' }}>
              <button
                onClick={() => handleEdit(cat)}
                style={{ cursor: 'pointer' }}
              >
                Editar
              </button>
              <button
                onClick={() => handleDelete(cat.id)}
                style={{ color: 'crimson', cursor: 'pointer' }}
              >
                Eliminar
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default App;