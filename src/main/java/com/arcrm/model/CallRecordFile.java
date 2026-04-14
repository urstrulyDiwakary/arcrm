package com.arcrm.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "call_record_file")
public class CallRecordFile implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "call_record_data_id", referencedColumnName = "id")
    private CallRecordDataEntity callRecordDataEntity;

    @Lob
    @Column(name = "audio_file", nullable = false)
    private byte[] audioFile;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CallRecordDataEntity getCallRecordDataEntity() {
        return callRecordDataEntity;
    }

    public void setCallRecordDataEntity(CallRecordDataEntity callRecordDataEntity) {
        this.callRecordDataEntity = callRecordDataEntity;
    }

    public byte[] getAudioFile() {
        return audioFile;
    }

    public void setAudioFile(byte[] audioFile) {
        this.audioFile = audioFile;
    }
}
