package com.medicore.web;

public class NotFoundException extends RuntimeException {
    public NotFoundException() { super("Page not found"); }
}
