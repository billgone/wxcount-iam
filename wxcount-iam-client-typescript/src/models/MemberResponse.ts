/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface MemberResponse {

    displayName?: string;

    isPrimary?: boolean;

    positionCode?: string;

    positionId?: string;

    teamCode?: string;

    teamId?: string;

    userId?: string;

    username?: string;
}

export function instanceOfMemberResponse(value: object): value is MemberResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function MemberResponseFromJSON(json: any): MemberResponse {
    return MemberResponseFromJSONTyped(json, false);
}

export function MemberResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): MemberResponse {
    if (json == null) {
        return json;
    }
    return {

        'displayName': json['displayName'] == null ? undefined : json['displayName'],
        'isPrimary': json['isPrimary'] == null ? undefined : json['isPrimary'],
        'positionCode': json['positionCode'] == null ? undefined : json['positionCode'],
        'positionId': json['positionId'] == null ? undefined : json['positionId'],
        'teamCode': json['teamCode'] == null ? undefined : json['teamCode'],
        'teamId': json['teamId'] == null ? undefined : json['teamId'],
        'userId': json['userId'] == null ? undefined : json['userId'],
        'username': json['username'] == null ? undefined : json['username'],
    };
}

export function MemberResponseToJSON(json: any): MemberResponse {
    return MemberResponseToJSONTyped(json, false);
}

export function MemberResponseToJSONTyped(value?: MemberResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'displayName': value['displayName'],
        'isPrimary': value['isPrimary'],
        'positionCode': value['positionCode'],
        'positionId': value['positionId'],
        'teamCode': value['teamCode'],
        'teamId': value['teamId'],
        'userId': value['userId'],
        'username': value['username'],
    };
}
