#!/bin/bash

java -DFCGI_PORT=9000 -cp "/app/out:/app/libs/*" org.example.Server &
apache2ctl -D FOREGROUND