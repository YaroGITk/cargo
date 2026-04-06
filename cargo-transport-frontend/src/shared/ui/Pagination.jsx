import React from 'react';

export function Pagination({ page, totalPages, onChange }) {
  return (
    <div className="pagination">
      <button type="button" disabled={page <= 0} onClick={() => onChange(page - 1)}>
        Назад
      </button>
      <span>{page + 1} / {Math.max(totalPages, 1)}</span>
      <button type="button" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>
        Вперед
      </button>
    </div>
  );
}
