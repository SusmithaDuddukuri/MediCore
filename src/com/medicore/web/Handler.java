package com.medicore.web;

@FunctionalInterface
public interface Handler {
    Response handle(Request request);
}
