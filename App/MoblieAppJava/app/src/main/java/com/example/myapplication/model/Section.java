package com.example.myapplication.model;

import java.util.List;

public class Section {
    private String title;
    private List<String> content;

    public Section(String title, List<String> content) {
        this.title = title;
        this.content = content;
    }

    public List<String> getContent() {
        return content;
    }

    public void setContent(List<String> content) {
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
