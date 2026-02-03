package com.ecommerce.repository;

import com.ecommerce.model.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface NodeRepository extends JpaRepository<Node, Long> {
    Optional<Node> findByNodeId(String nodeId);
    List<Node> findByStatus(Node.NodeStatus status);
    List<Node> findByType(Node.NodeType type);
    List<Node> findByRegion(String region);
    List<Node> findByNetwork(String network);
    
    @Query("SELECT n FROM Node n WHERE n.lastSeen >= :timestamp")
    List<Node> findActiveNodes(@Param("timestamp") LocalDateTime timestamp);
    
    @Query("SELECT COUNT(n) FROM Node n WHERE n.status = :status")
    Long countByStatus(@Param("status") Node.NodeStatus status);
    
    @Query("SELECT COUNT(n) FROM Node n WHERE n.type = :type")
    Long countByType(@Param("type") Node.NodeType type);
    
    @Query("SELECT n FROM Node n ORDER BY n.lastSeen DESC")
    List<Node> findLatestNodes();
}
