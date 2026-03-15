package com.grp.sptv.model;

import java.time.LocalDateTime;

public class SentimentTrend {
	private int id;
	private LocalDateTime time;
	private float sentimentScore;
	private int newsId;

	// Getters and Setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public LocalDateTime getTime() {
		return time;
	}

	public void setTime(LocalDateTime time) {
		this.time = time;
	}

	public float getSentimentScore() {
		return sentimentScore;
	}

	public void setSentimentScore(float sentimentScore) {
		this.sentimentScore = sentimentScore;
	}

	public int getNewsId() {
		return newsId;
	}

	public void setNewsId(int newsId) {
		this.newsId = newsId;
	}
}
