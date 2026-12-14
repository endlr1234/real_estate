package com.example.realestate.entity.file;

import com.example.realestate.entity.Room;
import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter
public class RoomFile {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ROOM_ID")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FILE_ID")
    private File file;
}
