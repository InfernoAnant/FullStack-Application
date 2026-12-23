package com.admitflow.Security.Auth.Service;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.admitflow.Exception.GeneralException;
import com.admitflow.Security.Auth.AuthErrors.AuthorizationFailureException;
import com.admitflow.Security.Auth.DTO.SignInDTO;
import com.admitflow.Security.Auth.DTO.SignUpDTO;
import com.admitflow.Security.Auth.DTO.TokenDTO;
import com.admitflow.Security.Auth.Entity.Users;
import com.admitflow.Security.Auth.Model.RefreshToken;
import com.admitflow.Security.Auth.Repo.RefreshTokenRepo;
import com.admitflow.Security.Cryptography.CryptoService;
import com.admitflow.Security.Repo.UserRepo;
import com.admitflow.Standards.Time;

@Service
public class UserService{
    private final UserRepo db;
    private final RefreshTokenService rtService;
    private final RefreshTokenRepo db2;
    private final JWTService jwtService;
    private final CryptoService encoder;
    private final AuthenticationManager authManager;

    @Autowired
    public UserService(UserRepo db,
            RefreshTokenService rtService,
            RefreshTokenRepo db2,
            JWTService jwtService,
            CryptoService encoder,
            AuthenticationManager authManager) {
        this.db = db;
        this.rtService = rtService;
        this.db2 = db2;
        this.jwtService = jwtService;
        this.encoder=encoder;
        this.authManager=authManager;
    }

    public void register(SignUpDTO dto) throws GeneralException {
        if (db.findByEmail(dto.email()) != null)
            throw new GeneralException("409:Email already exists");
        String encodedPassword = encoder.encodeBcrypt(dto.password()); 
        Users user = new Users(dto.email(),dto.username(),encodedPassword);
        db.save(user);
    }

    public TokenDTO login(SignInDTO dto) throws AuthorizationFailureException {
        Authentication auth = authManager
                .authenticate(new UsernamePasswordAuthenticationToken(dto.email(), dto.password()));
        if (!auth.isAuthenticated())
            throw new AuthorizationFailureException("Incorrect email or password");
        Users user = db.findByEmail(dto.email());
        user.setLastLogin(Time.now());
        db.save(user);
        return generateToken(user.getEmail(), user.getId(),user.getUsername());
    }

    

    private TokenDTO generateToken(String username, int id,String uniqueName) {
        String accessToken = jwtService.generateToken(username);
        String refreshToken = rtService.generateToken(username);
        String refreshTokenEncode = encoder.encodeSha256(refreshToken);
        db2.save(new RefreshToken(id, refreshTokenEncode));
        return new TokenDTO(accessToken, refreshToken,uniqueName);
    }

    public TokenDTO refresh(String refreshToken) throws AuthorizationFailureException {
        RefreshToken token = db2.findByToken(encoder.encodeSha256(refreshToken));
        if (token == null || rtService.isTokenExpired(refreshToken))
            throw new AuthorizationFailureException("Invalid Token");
        Users user = db.findById(token.getUserId()).orElseThrow(() -> new AuthorizationFailureException("Invalid User"));
        if (!user.getEmail().equals(rtService.extractUserName(refreshToken)))
            throw new AuthorizationFailureException("Invalid User");
        return generateToken(user.getEmail(), user.getId(),user.getUsername());
    }

    public void endSession(UserDetails usd) throws AuthorizationFailureException {
        if (usd == null) throw new AuthorizationFailureException("Invalid User");
        Users user = db.findByEmail(usd.getUsername());
        if (user == null)
            throw new AuthorizationFailureException("Invalid User");
        db2.deleteById(user.getId());
    }

    public int getUserIdByUsername(String username) throws GeneralException {
        Users user = db.findByUsername(username);
        if (user == null)
            throw new GeneralException("400:User not found");
        return user.getId();
    }
    public Set<Integer> getUserIdsByUsernames(Set<String> usernames) throws GeneralException {
        Set<Integer> ids = db.fetchAllIdsByUsernames(usernames);
        if (ids.isEmpty())
            throw new GeneralException("400:Users not found");
        return ids;
    }
    public String getUsernameByUserId(int userId) throws GeneralException {
        Users user = db.getReferenceById(userId);
        if (user == null)
            throw new GeneralException("400:User not found");
        return user.getUsername();
    }
    public Set<String> getUsernameByUserId(Set<Integer> ids) throws GeneralException {
        Set<String> usernames = db.fetchAllUsernamesByIds(ids);
        if (usernames.isEmpty())
            throw new GeneralException("404:No Participants");
        return usernames;
    }
}
