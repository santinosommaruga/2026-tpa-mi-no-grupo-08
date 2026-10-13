package ar.edu.utn.frba.ddsi.frontendserver.services.interfaces;

import ar.edu.utn.frba.ddsi.frontendserver.services.impl.WebApiCallerServiceImpl;

import java.util.List;

public interface WebApiCallerService {

    <T> T executeWithTokenRetry(WebApiCallerServiceImpl.ApiCall<T> apiCall);
    <T> T get(String path, Class<T> responseType);
    <T> List<T> getList(String path, Class<T> responseType);
    <T> T post(String path, Object body, Class<T> responseType);
    <T> T put(String path, Object body, Class<T> responseType);
    void delete(String path);
}
