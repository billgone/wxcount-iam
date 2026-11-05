  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictBool, StrictStr, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from wxcount_iam_client.models.team_brief import TeamBrief
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class UserDirectoryResponse(BaseModel):
     # noqa: E501
    display_name: Optional[StrictStr] = Field(default=None, alias="displayName")
    id: Optional[StrictStr] = None
    is_admin: Optional[StrictBool] = Field(default=None, alias="isAdmin")
    primary_email: Optional[StrictStr] = Field(default=None, alias="primaryEmail")
    roles: Optional[List[StrictStr]] = None
    status: Optional[StrictStr] = None
    teams: Optional[List[TeamBrief]] = None
    username: Optional[StrictStr] = None
    __properties: ClassVar[List[str]] = ["displayName", "id", "isAdmin", "primaryEmail", "roles", "status", "teams", "username"]

    @field_validator('status')
    def status_validate_enum(cls, value):

        if value is None:
            return value

        if value not in set(['active', 'inactive']):
            raise ValueError("must be one of enum values ('active', 'inactive')")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )

        _items = []
        if self.teams:
            for _item_teams in self.teams:
                if _item_teams:
                    _items.append(_item_teams.to_dict())
            _dict['teams'] = _items
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "displayName": obj.get("displayName"),
            "id": obj.get("id"),
            "isAdmin": obj.get("isAdmin"),
            "primaryEmail": obj.get("primaryEmail"),
            "roles": obj.get("roles"),
            "status": obj.get("status"),
            "teams": [TeamBrief.from_dict(_item) for _item in obj["teams"]] if obj.get("teams") is not None else None,
            "username": obj.get("username")
        })
        return _obj
