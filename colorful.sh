#!/bin/bash
# output colored text prompts on the console to enhance the readability of terminal scripts
# all text colors are given basic color copy,
# and the naming method is commonly used in front-end UI frameworks.
# no need to output text based on named parameters when using (of course it is better to use,
# but named parameters don t make sense on their own)
# @author 4everlynn
# @create 2019/12/12

while [[ $# -ge 1 ]] ; do
        case "$1" in
                --primary)
                   echo -e "\033[34m$2\033[0m"
                   break
                ;;
                --danger)
                    echo -e "\033[31m$2\033[0m"
                    break
                ;;
                --warn)
                    echo -e "\033[35m$2\033[0m"
                    break
                ;;
                --alert)
                     echo -e "\033[33m$2\033[0m"
                    break
                ;;
                 --success)
                     echo -e "\033[32m$2\033[0m"
                    break
                ;;
                *) echo "unknown parameter $1."
                    exit 1
                    break
                ;;
        esac
done
