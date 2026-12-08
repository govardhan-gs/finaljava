package com.blooddonor.model;

// Custom Exception class for invalid donor/recipient inputs
public class InvalidDonorException extends Exception {
    public InvalidDonorException(String message) {
        super(message);
    }
}
