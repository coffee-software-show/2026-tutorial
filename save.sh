#!/usr/bin/env bash
git status || echo "changes to save." 
git add . 
git commit -am 'updating... ' 
git push 
