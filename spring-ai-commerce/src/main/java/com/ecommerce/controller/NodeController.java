package com.ecommerce.controller;

import com.ecommerce.model.Node;
import com.ecommerce.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/nodes")
public class NodeController {
    @Autowired
    private NodeService nodeService;

    @GetMapping
    public ResponseEntity<List<Node>> getAllNodes() {
        return ResponseEntity.ok(nodeService.getAllNodes());
    }

    @GetMapping("/{nodeId}")
    public ResponseEntity<Node> getNodeById(@PathVariable String nodeId) {
        Optional<Node> node = nodeService.getNodeById(nodeId);
        return node.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Node>> getNodesByStatus(@PathVariable String status) {
        Node.NodeStatus nodeStatus = Node.NodeStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(nodeService.getNodesByStatus(nodeStatus));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Node>> getNodesByType(@PathVariable String type) {
        Node.NodeType nodeType = Node.NodeType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(nodeService.getNodesByType(nodeType));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<Node>> getNodesByRegion(@PathVariable String region) {
        return ResponseEntity.ok(nodeService.getNodesByRegion(region));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Node>> getActiveNodes() {
        return ResponseEntity.ok(nodeService.getActiveNodes());
    }

    @GetMapping("/latest")
    public ResponseEntity<List<Node>> getLatestNodes() {
        return ResponseEntity.ok(nodeService.getLatestNodes());
    }

    @PostMapping
    public ResponseEntity<Node> createNode(@RequestBody Node node) {
        return new ResponseEntity<>(nodeService.createNode(node), HttpStatus.CREATED);
    }

    @PutMapping("/{nodeId}")
    public ResponseEntity<Node> updateNode(@PathVariable String nodeId, @RequestBody Node node) {
        Optional<Node> existingNode = nodeService.getNodeById(nodeId);
        if (existingNode.isPresent()) {
            node.setNodeId(nodeId);
            return new ResponseEntity<>(nodeService.updateNode(node), HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{nodeId}")
    public ResponseEntity<Void> deleteNode(@PathVariable String nodeId) {
        nodeService.deleteNode(nodeId);
        return ResponseEntity.noContent().build();
    }
}
