/*-
 * #%L
 * ff4j-spring-rest-api
 * %%
 * Copyright (C) 2013 - 2026 FF4J
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

package org.ff4j.spring.rest.api.exceptions

import org.ff4j.services.constants.FeatureConstants.RESOURCE_FF4J
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type
import org.springframework.context.annotation.Configuration
import org.springframework.web.ErrorResponse
import org.springframework.web.reactive.config.WebFluxConfigurer
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * Registers the [FF4jProblemDetailInterceptor] for Spring MVC applications
 *
 * @author [Paul Williams](mailto:paul58914080@gmail.com)
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = Type.SERVLET)
@ConditionalOnClass(name = ["org.springframework.web.servlet.config.annotation.WebMvcConfigurer"])
class FF4jWebMvcProblemDetailConfiguration(
  @Value("\${ff4j.api.context-path:$RESOURCE_FF4J}") private val apiContextPath: String
) : WebMvcConfigurer {

  override fun addErrorResponseInterceptors(interceptors: MutableList<ErrorResponse.Interceptor>) {
    interceptors.add(FF4jProblemDetailInterceptor(apiContextPath))
  }
}

/**
 * Registers the [FF4jProblemDetailInterceptor] for Spring WebFlux applications
 *
 * @author [Paul Williams](mailto:paul58914080@gmail.com)
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = Type.REACTIVE)
class FF4jWebFluxProblemDetailConfiguration(
  @Value("\${ff4j.api.context-path:$RESOURCE_FF4J}") private val apiContextPath: String
) : WebFluxConfigurer {

  override fun addErrorResponseInterceptors(interceptors: MutableList<ErrorResponse.Interceptor>) {
    interceptors.add(FF4jProblemDetailInterceptor(apiContextPath))
  }
}
