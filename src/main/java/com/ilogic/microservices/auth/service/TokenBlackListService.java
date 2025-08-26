package com.ilogic.microservices.auth.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.exception.TokenNotFoundException;
import com.ilogic.microservices.auth.model.TokenBlackList;
import com.ilogic.microservices.auth.repo.TokenBlackListRepo;

@Service
public class TokenBlackListService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(TokenBlackListService.class);

    @Autowired
    TokenBlackListRepo tokenBlackListRepo;

    public Boolean isBlackListed( String jti ) throws TokenNotFoundException {
        Optional<TokenBlackList> token = tokenBlackListRepo.findByJti(jti);
        if ( token.isPresent() ) {
            return token.get().isBlackListed();
        } else {
            throw new TokenNotFoundException(jti);
        }
    }

    @Async
    @Transactional
    public void addToEnabledList(Long userId, String jti, Long expired ) {
    	//logger.info("addToEnabledList - userId {} - jti {} - expired {}", 
    	//		userId, jti, expired);
        // clean all black listed tokens for user
        List<TokenBlackList> list = tokenBlackListRepo.queryAllByUserIdAndIsBlackListedTrue(userId);
        if ((list != null) && (list.size() > 0)) {
            list.forEach(
                    token -> {
                        token.setBlackListed(true);
                        tokenBlackListRepo.save(token);
                    }
            );
        }
        // Add new token white listed
        TokenBlackList tokenBlackList = new TokenBlackList(userId, jti, expired);
        tokenBlackList.setBlackListed(false);
        tokenBlackListRepo.save(tokenBlackList);
        tokenBlackListRepo.deleteAllByUserIdAndExpiresBefore(userId, new Date().getTime());
    }

    @Async
    @Transactional
    public void addToBlackList(String jti ) throws TokenNotFoundException {
    	//logger.info("addToBlackList - jti {}", jti);
    	if (jti != null) {
	        Optional<TokenBlackList> tokenBlackList = tokenBlackListRepo.findByJti(jti);
	        if ( tokenBlackList.isPresent() ) {
	            tokenBlackList.get().setBlackListed(true);
	            tokenBlackListRepo.save(tokenBlackList.get());
	        } else throw new TokenNotFoundException(jti);
    	}
    }
}
