<table id="timeline">
    <caption>Histórico do lote</caption>
    <thead>
    <tr><th>Data</th><th>Etapa</th><th>Estação</th><th>Peneira</th><th>Tulha</th><th>Resultado</th><th>Rota</th><th>Usuário</th></tr>
    </thead>
    <tbody>
    <?php foreach ($timeline as $etapa): ?>
        <tr>
            <td><?= htmlspecialchars($etapa['dataHora']) ?></td>
            <td><?= htmlspecialchars($etapa['descricao']) ?></td>
            <td><?= htmlspecialchars($etapa['estacao']) ?></td>
            <td><?= htmlspecialchars($etapa['peneira']) ?></td>
            <td><?= htmlspecialchars($etapa['tulha']) ?></td>
            <td><?= htmlspecialchars($etapa['resultado']) ?></td>
            <td><?= htmlspecialchars($etapa['rota']) ?></td>
            <td><?= htmlspecialchars($etapa['usuario']) ?></td>
        </tr>
    <?php endforeach; ?>
    </tbody>
</table>
