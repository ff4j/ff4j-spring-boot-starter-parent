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

import org.springframework.http.HttpRequest
import org.springframework.http.ProblemDetail
import org.springframework.web.ErrorResponse
import java.net.URI

/**
 * Sets the request path as the `instance` of the problem details returned by the FF4J endpoints.
 *
 * Spring Framework 7.1 no longer does this by default. Problem details of other endpoints of the host application are
 * left untouched.
 *
 * @author [Paul Williams](mailto:paul58914080@gmail.com)
 */
class FF4jProblemDetailInterceptor(private val apiContextPath: String) : ErrorResponse.Interceptor {

  override fun handleError(detail: ProblemDetail, errorResponse: ErrorResponse?) {
    // the request is needed to determine the instance, see the overload below which is the one invoked by spring
  }

  override fun handleError(detail: ProblemDetail, errorResponse: ErrorResponse?, request: HttpRequest) {
    val path = request.uri.rawPath
    // not a prefix match, as the application may itself be deployed under a context path
    if (detail.instance == null && "$path/".contains("$apiContextPath/")) {
      detail.instance = URI.create(path)
    }
  }
}
