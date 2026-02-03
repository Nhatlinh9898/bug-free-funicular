package com.embc.blockchain.api;

import com.embc.blockchain.network.Node;
import com.embc.blockchain.network.P2PNetwork;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/node")
@RequiredArgsConstructor
public class NodeController {
    
    private final P2PNetwork p2pNetwork;
    private final MonitoringService monitoringService;

    @GetMapping
    public ResponseEntity<List<Node>> getAllNodes() {
        List<Node> nodes = p2pNetwork.getNodes();
        monitoringService.recordActiveNodes(nodes.size());
        return ResponseEntity.ok(nodes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Node> getNode(@PathVariable String id) {
        Node node = p2pNetwork.getNode(id);
        if (node == null) {
            return ResponseEntity.notFound().build();
        }
        monitoringService.recordNodeLatency(id, node.getLastPingTime());
        return ResponseEntity.ok(node);
    }

    @PostMapping
    public ResponseEntity<Node> registerNode(@RequestBody Node node) {
        p2pNetwork.registerNode(node.getNodeId(), node.getAddress());
        monitoringService.recordActiveNodes(1);
        return ResponseEntity.ok(node);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> unregisterNode(@PathVariable String id) {
        p2pNetwork.unregisterNode(id);
        monitoringService.recordActiveNodes(-1);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getNodeMetrics() {
        Map<String, Object> metrics = p2pNetwork.getNodeMetrics();
        monitoringService.recordNetworkLatency(System.currentTimeMillis());
        return ResponseEntity.ok(metrics);
    }

    @PostMapping("/sync")
    public ResponseEntity<Void> syncBlockchain() {
        p2pNetwork.syncBlockchain();
        monitoringService.recordNetworkLatency(System.currentTimeMillis());
        return ResponseEntity.ok().build();
    }
}
