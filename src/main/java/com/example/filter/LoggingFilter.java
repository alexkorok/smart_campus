package com.example.filter;

import java.io.IOException;
import java.util.logging.Logger;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());
    private static final String REQUEST_METHOD = LoggingFilter.class.getName() + ".method";
    private static final String REQUEST_URI = LoggingFilter.class.getName() + ".uri";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        requestContext.setProperty(REQUEST_METHOD, requestContext.getMethod());
        requestContext.setProperty(REQUEST_URI, requestContext.getUriInfo().getRequestUri().toString());
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        LOGGER.info("HTTP " + requestContext.getProperty(REQUEST_METHOD)
                + " " + requestContext.getProperty(REQUEST_URI)
                + " -> " + responseContext.getStatus());
    }
}
