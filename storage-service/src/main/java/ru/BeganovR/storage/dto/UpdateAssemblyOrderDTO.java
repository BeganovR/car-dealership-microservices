package ru.BeganovR.storage.dto;

import java.util.UUID;

public record UpdateAssemblyOrderDTO(String status, UUID employeeId, String failReason) {}
