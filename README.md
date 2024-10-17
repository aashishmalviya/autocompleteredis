# Search Autocomplete System - Setup Guide

A real-time autocomplete system using Java, Kafka (KRaft mode), and Redis with popularity-based ranking.


## Prerequisites

### 1. Install Java 17+

**Download:** [Adoptium JDK 17](https://adoptium.net/) or [Oracle JDK 17](https://www.oracle.com/java/technologies/downloads/)

**Steps:**
1. Download the Windows x64 Installer (`.msi` or `.exe`)
2. Run the installer
3. Check "Add to PATH" during installation
4. Verify installation:
```
java -version
# Expected: java version "17.x.x" or higher
```

### 2. Install Docker Desktop

**Download:** [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop/)

**Steps:**
1. Download Docker Desktop Installer
2. Run `Docker Desktop Installer.exe`
3. Check "Use WSL 2 instead of Hyper-V" (recommended)
4. Click "OK" and complete installation
5. **Restart your computer**
6. Start Docker Desktop from Start Menu
7. Accept the license agreement
8. Verify installation:
```
docker --version
docker-compose --version
```

**Important:** Docker Desktop must be running before starting the project.

### 3. Verify Ports Available

Ensure these ports are free:
```
netstat -an | findstr "6379 9092 8080"
# Should return nothing (ports available)
```

---

## Project Setup

### Step 1: Create Project Structure

```
mkdir autocomplete_redis
cd autocomplete_redis
```

### Step 2: Add All Project Files

Copy all provided files into the project directory:

```
autocomplete_redis/
├── docker-compose.yml
├── build.gradle
├── settings.gradle
├── .gitignore
└── src/
    └── main/
        ├── java/com/autocomplete/...
        └── resources/application.properties
```

### Step 3: Add Gradle Wrapper (Optional but Recommended)

If `gradlew.bat` is not included:
```
gradle wrapper --gradle-version 8.5
```

---

## Deployment Steps

### Step 1: Start Docker Containers

```
# Ensure Docker Desktop is running first!

# Start Kafka and Redis
docker-compose up -d

# Verify containers are running
docker ps

# Expected output: 2 containers (kafka, redis) with status "Up"
```

**Wait 20 seconds** for Kafka to fully initialize.

### Step 2: Verify Docker Services

```
# Check Kafka logs
docker logs kafka

# Should see: "Kafka Server started"

# Check Redis
docker exec -it redis redis-cli ping
# Should return: PONG
```

### Step 3: Build the Application

```
# Using Gradle wrapper (recommended)
.\gradlew build

# OR using installed Gradle
gradle build

# Expected: BUILD SUCCESSFUL
```

### Step 4: Run the Application

```
.\gradlew run

# OR
gradle run
```

**Expected output:**
```
Starting Autocomplete Application...
Kafka Consumer started...
Loading initial search terms...
Initial data loaded: 25 terms
HTTP Server started on port 8080
Try: http://localhost:8080/autocomplete?q=jav

Commands:
  add <term> <score> - Add a new search term
  exit - Shutdown application

>
```

---

## Testing the Application

### Test 1: Web Browser

Open your browser and navigate to:
```
http://localhost:8080/autocomplete?q=jav
```

**Expected response:**
```
{
  "query": "jav",
  "suggestions": ["javascript", "java"],
  "count": 2
}
```

### Test 2: PowerShell/CMD

```
curl http://localhost:8080/autocomplete?q=pro
curl http://localhost:8080/autocomplete?q=dat&limit=5
curl http://localhost:8080/autocomplete?q=spring
```

### Test 3: Add New Terms

In the application console:
```
> add angular 150
> add android 200
> add apache 180
```

Then test:
```
http://localhost:8080/autocomplete?q=an
```

---

## Shutdown

### Stop Application

In the application console:
```
> exit
```

### Stop Docker Containers

```
# Stop containers (keeps data)
docker-compose down

# Stop and remove all data
docker-compose down -v
```

---

## Troubleshooting

### Issue: "Connection refused" to Kafka

**Solution:**
```
# Check if Kafka is running
docker logs kafka | findstr "started"

# Restart Kafka
docker-compose restart kafka

# Wait 20 seconds
timeout /t 20
```

### Issue: "Port already in use"

**Solution:**
```
# Find process using the port (e.g., 8080)
netstat -ano | findstr :8080

# Kill the process (replace <PID>)
taskkill /PID <PID> /F
```

### Issue: Docker won't start

**Solution:**
1. Ensure WSL 2 is installed
2. Enable virtualization in BIOS
3. Restart Docker Desktop
4. Check Docker logs in system tray

### Issue: No suggestions returned

**Solution:**
```
# Verify data in Redis
docker exec -it redis redis-cli

# In Redis CLI:
KEYS prefix:*
# Should show: prefix:ja, prefix:jav, etc.

# Check specific prefix
ZREVRANGE prefix:ja 0 -1 WITHSCORES

# Exit Redis CLI
exit
```

### Issue: Gradle build fails

**Solution:**
```
# Clear Gradle cache
.\gradlew clean --refresh-dependencies

# Rebuild
.\gradlew build
```

---

## Quick Start

```
# 1. Ensure Docker Desktop is running
# 2. Start services
docker-compose up -d

# 3. Wait 20 seconds
timeout /t 20

# 4. Build and run
.\gradlew build
.\gradlew run

# 5. Test
curl http://localhost:8080/autocomplete?q=jav

# 6. Shutdown
# Type "exit" in application console, then:
docker-compose down
```

## Support

If you encounter issues:
1. Check Docker Desktop is running
2. Verify all ports are free
3. Review error messages in console
4. Check Docker logs: `docker logs kafka` and `docker logs redis`