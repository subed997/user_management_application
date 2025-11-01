package in.ashokit.repository;

import in.ashokit.entity.StateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StateRepository extends JpaRepository<StateEntity, Integer>
{
    public List<StateEntity> findByCountryCountryId(Integer countryId);
}
