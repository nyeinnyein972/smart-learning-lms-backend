package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Option;
import com.hmi.s_lms.repository.OptionRepository;

@Service
public class OptionServiceImpl implements OptionService {
	
	private final OptionRepository optionrepository;

	public OptionServiceImpl(OptionRepository optionrepository) {
		super();
		this.optionrepository = optionrepository;
	}

	@Override
	public Option create(Option option) {
		// TODO Auto-generated method stub
		return optionrepository.save(option);
	}

	@Override
	public List<Option> getByQuestion(Long questionId) {
		// TODO Auto-generated method stub
		return optionrepository.findByQuestionId(questionId);
	}

	@Override
	public Optional<Option> getById(Long id) {
		// TODO Auto-generated method stub
		return optionrepository.findById(id);
	}

	@Override
	public Option update(Option option, Long id) {
		// TODO Auto-generated method stub
		Option old = optionrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Option not found"));

        old.setOptionText(option.getOptionText());
        old.setIsCorrect(option.getIsCorrect());
        old.setQuestion(option.getQuestion());

        return optionrepository.save(old);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		optionrepository.deleteById(id);
	}

}
