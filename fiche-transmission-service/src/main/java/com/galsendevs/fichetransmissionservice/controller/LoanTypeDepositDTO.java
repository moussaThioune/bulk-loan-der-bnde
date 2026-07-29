package com.galsendevs.fichetransmissionservice.controller;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanTypeDepositDTO {

    private String id;
    private String depositAccountId;
    private String creditTypeId;
}