FROM eclipse-temurin:17-jdk

WORKDIR /app

# Gradle 설치
RUN apt-get update && apt-get install -y wget unzip && \
    wget https://services.gradle.org/distributions/gradle-8.5-bin.zip && \
    unzip gradle-8.5-bin.zip && \
    mv gradle-8.5 /opt/gradle && \
    rm gradle-8.5-bin.zip && \
    apt-get remove -y wget unzip && \
    apt-get autoremove -y && \
    rm -rf /var/lib/apt/lists/*

ENV PATH="/opt/gradle/bin:${PATH}"

# Gradle wrapper와 build 파일들 복사
COPY gradlew .
COPY gradle gradle
COPY build.gradle .

# 소스 코드 복사
COPY src src

# Windows 줄바꿈 문자(CRLF)를 Linux 줄바꿈 문자(LF)로 변환
RUN sed -i 's/\r$//' ./gradlew

# 권한 설정
RUN chmod +x ./gradlew

# 애플리케이션 빌드
RUN gradle build -x test

# 실행 가능한 JAR 파일만 복사
RUN find build/libs -name "*.jar" -type f -exec cp {} app.jar \;

# 포트 노출
EXPOSE 8080

# 애플리케이션 실행
ENTRYPOINT ["java", "-jar", "app.jar"]
