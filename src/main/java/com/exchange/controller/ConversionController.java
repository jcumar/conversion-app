package com.exchange.controller;

import com.exchange.dto.request.ConversionRequest;
import com.exchange.dto.response.ConversionResponse;
import com.exchange.dto.response.ErrorResponse;
import com.exchange.entity.ConversionRecord;
import com.exchange.repository.ConversionRecordRepository;
import com.exchange.service.ConversionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class ConversionController {
    private final ConversionService conversionService;
    private final ConversionRecordRepository repository;

    @PostMapping("/convert")
    public ResponseEntity<ConversionResponse> convert(@Valid @RequestBody ConversionRequest request) {
        ConversionResponse response = conversionService.convert(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ConversionResponse>> getHistory() {
        List<ConversionRecord> records = repository.findTop10ByOrderByTimestampDesc();

        List<ConversionResponse> responses = records.stream()
            .map(record -> ConversionResponse.builder()
                .from(record.getFromCurrency())
                .to(record.getToCurrency())
                .originalAmount(record.getOriginalAmount())
                .convertedAmount(record.getConvertedAmount())
                .rate(record.getRate())
                .timestamp(record.getTimestamp())
                .build())
            .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getAllErrors().stream()
            .map(ObjectError::getDefaultMessage)
            .collect(Collectors.joining(", "));

        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                .error("Validation Error")
                .message(errors)
                .status(400)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }
}
