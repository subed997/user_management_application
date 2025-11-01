package in.ashokit.service.Impl;

import in.ashokit.dto.*;
import in.ashokit.entity.CityEntity;
import in.ashokit.entity.CountryEntity;
import in.ashokit.entity.StateEntity;
import in.ashokit.entity.UserEntity;
import in.ashokit.repository.CityRepository;
import in.ashokit.repository.CountryRepository;
import in.ashokit.repository.StateRepository;
import in.ashokit.repository.UserRepository;
import in.ashokit.service.EmailService;
import in.ashokit.service.UserService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Random;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private CountryRepository countryRepo;

    private StateRepository stateRepo;

    private CityRepository cityRepo;

    private UserRepository userRepo;

    private EmailService emailService;

    private ModelMapper mapper;


    @Override
    public List<CountryDto> getCountries() {

        List<CountryEntity> countries = countryRepo.findAll();
        return countries.stream()
                .map(country -> mapper.map(country, CountryDto.class))
                .toList();
    }

    @Override
    public List<StateDto> getStates(Integer countryId) {
        List<StateEntity> states = stateRepo.findByCountryCountryId(countryId);
        return states.stream()
                .map(state -> mapper.map(state, StateDto.class))
                .toList();

    }

    @Override
    public List<CityDto> getCities(Integer stateId) {
        List<CityEntity> cities = cityRepo.findByStateStateId(stateId);
        return cities.stream()
                .map(city -> mapper.map(city, CityDto.class))
                .toList();
    }

    @Override
    public boolean isEmailUnique(String email) {
        return !userRepo.existsByEmail(email);
    }

    @Override
    public boolean register(UserDto userDto) {
        UserEntity user = mapper.map(userDto, UserEntity.class);
        user.setPwd(generateRandomPwd(5));
        user.setPwdUpdated("NO");

        CountryEntity country = countryRepo.findById(userDto.getCountryId()).orElseThrow();
        StateEntity state = stateRepo.findById(userDto.getStateId()).orElseThrow();
        CityEntity city = cityRepo.findById(userDto.getCityId()).orElseThrow();

        user.setCountry(country);
        user.setState(state);
        user.setCity(city);

            UserEntity savedUser = userRepo.save(user);
            if (savedUser.getUserId() != null) {
            String subject = "Ashok-IT Your Account Created";
            String body = "<h2> Your Temporary Pwd :"+user.getPwd();
             return emailService.sendEmail(subject, body, userDto.getEmail());
        }
        return false;
    }

    @Override
    public UserDto login(String email, String pwd) {
        UserEntity userEntity = userRepo.findByEmailAndPwd(email, pwd);
        if (userEntity != null) {
            return mapper.map(userEntity, UserDto.class);
        }
        return null;
    }

    @Override
    public boolean resetPwd(ResetPwdDto resetPwdDto) {
        UserEntity userEntity = userRepo.findByEmail(resetPwdDto.getEmail());

        if (userEntity != null) {
            userEntity.setPwd(resetPwdDto.getNewPwd());
            userEntity.setPwdUpdated("YES");
            userRepo.save(userEntity); // update the record
            return true;
        }
        return false;
    }

    @Override
    public QuoteApiResponseDto getQuote() {
        String apiUrl ="https://dummyjson.com/quotes/random";
        RestTemplate rt = new RestTemplate();
        return rt.getForEntity(apiUrl, QuoteApiResponseDto.class).getBody();
    }
    private String generateRandomPwd(int pwdLength) {
        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456789";
         StringBuilder buffer = new StringBuilder(pwdLength);
        for (int i = 0; i < pwdLength; i++) {
            int randomIndex = random.nextInt(chars.length());
            char ch = chars.charAt(randomIndex);
            buffer.append(ch);
        }
        return buffer.toString();
 
    }
}
