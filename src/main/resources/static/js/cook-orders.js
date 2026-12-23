// AJAX: kuchyňa sa každých 15 sekúnd opýta servera, koľko je nových objednávok.
// Ide o GET (iba čítanie), preto CSRF token netreba – ten chráni iba POST/PUT/DELETE.
const newOrdersAlert = document.getElementById('new-orders-alert');

if (newOrdersAlert) {
    const countUrl = newOrdersAlert.dataset.countUrl;
    const initialCount = Number(newOrdersAlert.dataset.initialCount);
    const countLabel = document.getElementById('new-orders-count');

    const checkNewOrders = () => {
        fetch(countUrl, { headers: { 'Accept': 'application/json' } })
            .then(response => {
                // po vypršaní session server vráti prihlasovaciu stránku, nie JSON
                const isJson = (response.headers.get('Content-Type') || '').includes('application/json');
                if (!response.ok || !isJson) { throw new Error('Neplatná odpoveď servera'); }
                return response.json();
            })
            .then(data => {
                if (data.count > initialCount) {
                    countLabel.textContent = data.count - initialCount;
                    newOrdersAlert.classList.remove('d-none');
                    newOrdersAlert.classList.add('d-flex');
                    document.title = '(' + data.count + ') Kuchyňa – Pizzeria';
                }
            })
            .catch(() => { /* ďalší pokus o 15 s */ });
    };

    setInterval(checkNewOrders, 15000);
}
