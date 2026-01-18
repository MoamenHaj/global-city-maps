package org.gcm.server.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "map_version",
        uniqueConstraints = @UniqueConstraint(name = "uq_map_version", columnNames = {"map_id", "version_no"}))
public class MapVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "version_id")
    private Long versionId;

    @Column(name = "map_id", nullable = false)
    private Long mapId;

    @Column(name = "version_no", nullable = false)
    private int versionNo;

    @Column(name = "released_at", nullable = false)
    private Timestamp releasedAt;

    @Column(name = "notes", length = 500)
    private String notes;

    public MapVersion() {}

    public MapVersion(Long mapId, int versionNo, String notes) {
        this.mapId = mapId;
        this.versionNo = versionNo;
        this.notes = notes;
        this.releasedAt = new Timestamp(System.currentTimeMillis());
    }

    public Long getVersionId() { return versionId; }
    public Long getMapId() { return mapId; }
    public int getVersionNo() { return versionNo; }
    public Timestamp getReleasedAt() { return releasedAt; }
    public String getNotes() { return notes; }
}
