package com.shotly.repository;

import com.shotly.entity.Click;
import com.shotly.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClickRepository extends JpaRepository<Click, Long> {
    List<Click> findAllByUrl(Url url);

    int countByUrl(Url url);
}
