package com.galsendevs.fichetransmissionservice.dto.parametrage;

public record AppResponse<T>(int responseCode, T data) {
}
