// Sorts a table when a column title is clicked, filters it with the search field, and asks before deleting.

for (const table of document.querySelectorAll('table')) {
    table.querySelectorAll('th:not([data-fixed])').forEach(title => {
        const button = document.createElement('button');
        button.type = 'button';
        button.append(...title.childNodes);
        button.addEventListener('click', () => sort(table, title));
        title.append(button);
    });
}

function sort(table, title) {
    const direction = title.getAttribute('aria-sort') === 'ascending' ? 'descending' : 'ascending';
    table.querySelectorAll('th').forEach(other => other.removeAttribute('aria-sort'));
    title.setAttribute('aria-sort', direction);
    const text = row => row.cells[title.cellIndex].textContent.trim();
    const rows = [...table.tBodies[0].rows].sort((a, b) => compare(text(a), text(b)));
    table.tBodies[0].append(...(direction === 'ascending' ? rows : rows.reverse()));
}

function compare(a, b) {
    return isNaN(a) || isNaN(b) ? a.localeCompare(b, 'en', { numeric: true }) : a - b;
}

document.querySelector('[data-search]')?.addEventListener('input', event => {
    const wanted = event.target.value.trim().toLowerCase();
    for (const row of document.querySelectorAll('tbody tr')) {
        row.hidden = !row.textContent.toLowerCase().includes(wanted);
    }
});

document.addEventListener('submit', event => {
    const question = event.target.dataset.confirm;
    if (question && !confirm(question)) {
        event.preventDefault();
    }
});
