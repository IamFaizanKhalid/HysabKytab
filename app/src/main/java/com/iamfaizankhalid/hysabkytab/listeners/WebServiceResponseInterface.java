package com.iamfaizankhalid.hysabkytab.listeners;

public interface WebServiceResponseInterface {
    void onWebServiceError(String webServiceResponseInterfaceText);

    <T> T[] onWebServiceResult(T hkbCategory);
}
