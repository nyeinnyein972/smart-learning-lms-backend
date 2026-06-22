package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Option;

public interface OptionService {
	
	Option create(Option option);

    List<Option> getByQuestion(Long questionId);

    Optional<Option> getById(Long id);

    Option update(Option option, Long id);

    void delete(Long id);

}
