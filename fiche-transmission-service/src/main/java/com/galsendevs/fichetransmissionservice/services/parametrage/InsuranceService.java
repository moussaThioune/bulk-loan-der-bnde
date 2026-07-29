package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;

import java.util.List;

public interface InsuranceService {

    Insurance create(Insurance insurance);

    Insurance update(String id, Insurance insurance);

    Insurance getById(String id);

    List<Insurance> getAll();

    void delete(String id);
}
