document.addEventListener('DOMContentLoaded', function() {
    // Initialize sections
    const sections = ['dashboard', 'blocks', 'transactions', 'nodes'];
    sections.forEach(section => {
        const el = document.getElementById(section);
        if (el) el.style.display = 'none';
    });
    document.getElementById('dashboard').style.display = 'block';

    // Navigation
    document.querySelectorAll('.list-group-item').forEach(item => {
        item.addEventListener('click', function() {
            const target = this.getAttribute('href').substring(1);
            sections.forEach(section => {
                document.getElementById(section).style.display = 'none';
            });
            document.getElementById(target).style.display = 'block';
            document.querySelectorAll('.list-group-item').forEach(i => i.classList.remove('active'));
            this.classList.add('active');
        });
    });

    // Update metrics
    function updateMetrics() {
        fetch('/api/blockchain/height')
            .then(response => response.json())
            .then(data => document.getElementById('blockHeight').textContent = data);

        fetch('/api/node/metrics')
            .then(response => response.json())
            .then(data => {
                document.getElementById('activeNodes').textContent = data.activeNodes;
                document.getElementById('blockTime').textContent = data.blockTime + 'ms';
            });

        fetch('/api/transaction/count')
            .then(response => response.json())
            .then(data => document.getElementById('transactions').textContent = data);
    }

    // Fetch blocks
    function fetchBlocks() {
        fetch('/api/blockchain/blocks')
            .then(response => response.json())
            .then(blocks => {
                const tbody = document.getElementById('blocksTable');
                tbody.innerHTML = blocks.map(block => `
                    <tr>
                        <td>${block.hash.substring(0, 10)}...</td>
                        <td>${block.height}</td>
                        <td>${new Date(block.timestamp).toLocaleString()}</td>
                        <td>${block.transactions.length}</td>
                    </tr>
                `).join('');
            });
    }

    // Fetch transactions
    function fetchTransactions() {
        fetch('/api/transaction')
            .then(response => response.json())
            .then(transactions => {
                const tbody = document.getElementById('transactionsTable');
                tbody.innerHTML = transactions.map(tx => `
                    <tr>
                        <td>${tx.id.substring(0, 10)}...</td>
                        <td>${tx.from}</td>
                        <td>${tx.to}</td>
                        <td>${tx.amount}</td>
                        <td>${tx.status}</td>
                    </tr>
                `).join('');
            });
    }

    // Fetch nodes
    function fetchNodes() {
        fetch('/api/node')
            .then(response => response.json())
            .then(nodes => {
                const tbody = document.getElementById('nodesTable');
                tbody.innerHTML = nodes.map(node => `
                    <tr>
                        <td>${node.id}</td>
                        <td>${node.address}</td>
                        <td>${node.status}</td>
                        <td>${node.latency}ms</td>
                    </tr>
                `).join('');
            });
    }

    // Initial data load
    updateMetrics();
    fetchBlocks();
    fetchTransactions();
    fetchNodes();

    // Update metrics every 10 seconds
    setInterval(updateMetrics, 10000);
});
