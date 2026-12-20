package com.miraclesoft.miracleaiassist.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "conversation_id", nullable = false)
	private Conversation conversation;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MessageRole role;

	// these are for local
//    @Lob
//    @Column(nullable = false, columnDefinition = "LONGTEXT")
//    private String content;
	
	
	//this for prod
	
	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;

	@Column(length = 50)
	private String provider;

	@Column(length = 150)
	private String model;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public enum MessageRole {
		USER, ASSISTANT, SYSTEM
	}

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}
}