package com.grp.sptv.model;

import java.time.LocalDateTime;
import java.util.List;

public class News {
	private int id;
	private int heat;
	private String content;
	private String keywords;
	private LocalDateTime time;
	private Float predictedSentiment;
	private List<SentimentTrend> sentimentTrends;

	// Getters and Setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getHeat() {
		return heat;
	}

	public void setHeat(int heat) {
		this.heat = heat;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getKeywords() {
		return keywords;
	}

	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}

	public LocalDateTime getTime() {
		return time;
	}

	public void setTime(LocalDateTime time) {
		this.time = time;
	}

	public Float getPredictedSentiment() {
		return predictedSentiment;
	}

	public void setPredictedSentiment(Float predictedSentiment) {
		this.predictedSentiment = predictedSentiment;
	}

	public List<SentimentTrend> getSentimentTrends() {
		return sentimentTrends;
	}

	public void setSentimentTrends(List<SentimentTrend> sentimentTrends) {
		this.sentimentTrends = sentimentTrends;
	}
}
