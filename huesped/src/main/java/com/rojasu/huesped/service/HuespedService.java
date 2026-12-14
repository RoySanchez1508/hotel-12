package com.rojasu.huesped.service;

import com.rojasu.commons.dto.huesped.HuespedRequest;
import com.rojasu.commons.dto.huesped.HuespedResponse;
import com.rojasu.commons.service.CrudService;

public interface HuespedService extends CrudService<HuespedRequest, HuespedResponse> {

    HuespedResponse obtenerHuespedPorIdSinEstado(Long id);
}
